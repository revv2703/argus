package com.argus.service.ml;

import com.argus.core.Transaction;
import ai.onnxruntime.*;

import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class FraudInferenceService {

    private OrtEnvironment env;
    private OrtSession session;

    public FraudInferenceService() {
        try {
            // 1. Initialize ONNX Environment
            this.env = OrtEnvironment.getEnvironment();

            // 2. Load Model from Resources
            InputStream modelStream = getClass().getClassLoader().getResourceAsStream("fraud_model.onnx");
            if (modelStream == null) {
                throw new RuntimeException("fraud_model.onnx not found in resources!");
            }
            byte[] modelArray = modelStream.readAllBytes();

            // 3. Create Session
            this.session = env.createSession(modelArray, new OrtSession.SessionOptions());
            System.out.println("ML Model Loaded Successfully!");

        } catch (Exception e) {
            throw new RuntimeException("Failed to load ONNX model", e);
        }
    }

    public boolean isFraud(Transaction txn) {
        try {
            // 4. Prepare Inputs (Tensors)
            // The model expects inputs in shape [BatchSize, 1]
            // We are sending BatchSize = 1

            // Input: amount (Float)
            float[][] amountData = new float[][]{{txn.amount.floatValue()}};
            OnnxTensor amountTensor = OnnxTensor.createTensor(env, amountData);

            // Input: merchant (String)
            String[][] merchantData = new String[][]{{txn.merchant}};
            OnnxTensor merchantTensor = OnnxTensor.createTensor(env, merchantData);

            // Input: location (String)
            String[][] locationData = new String[][]{{txn.location}};
            OnnxTensor locationTensor = OnnxTensor.createTensor(env, locationData);

            // Map inputs to names expected by Python script
            Map<String, OnnxTensor> inputs = new HashMap<>();
            inputs.put("amount", amountTensor);
            inputs.put("merchant", merchantTensor);
            inputs.put("location", locationTensor);

            // 5. Run Inference
            OrtSession.Result result = session.run(inputs);

            // 6. Parse Output
            // Isolation Forest outputs:
            // "label": LongTensor (-1 for anomaly, 1 for normal)
            // "scores": FloatTensor (raw score)

            // Cast to 2D array (long[][])
            long[][] labels = (long[][]) result.get("label").get().getValue();

            // Get the first item from the first batch
            long prediction = labels[0][0];

            // Cleanup to avoid memory leaks
            result.close();
            amountTensor.close();
            merchantTensor.close();
            locationTensor.close();

            // Return true if Anomaly (-1)
            return prediction == -1;

        } catch (Exception e) {
            e.printStackTrace();
            return false; // Default to not fraud on error
        }
    }
}