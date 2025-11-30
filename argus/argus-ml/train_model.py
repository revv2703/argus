import pandas as pd
import numpy as np
import clickhouse_connect
from sklearn.ensemble import IsolationForest
from sklearn.pipeline import Pipeline
from sklearn.compose import ColumnTransformer
from sklearn.preprocessing import OneHotEncoder, StandardScaler
from skl2onnx import to_onnx
from skl2onnx.common.data_types import FloatTensorType, StringTensorType

# 1. Connect to ClickHouse
print(">>> Connecting to Data Lake...")
client = clickhouse_connect.get_client(host='localhost', port=8123)

# 2. Fetch Data (Training on the last 10,000 transactions)
query = "SELECT amount, merchant, location FROM transaction_history ORDER BY ts DESC LIMIT 10000"
df = client.query_df(query)

if df.empty:
    print("❌ No data found in ClickHouse! Run the datagen.py script first.")
    exit()

print(f">>> Fetched {len(df)} transactions for training.")

# 3. Define the Pipeline
# - Amount: Scaled (StandardScaler)
# - Merchant/Location: One-Hot Encoded (Converted to 0s and 1s)
preprocessor = ColumnTransformer(
    transformers=[
        ('num', StandardScaler(), ['amount']),
        ('cat', OneHotEncoder(handle_unknown='ignore', sparse_output=False), ['merchant', 'location'])
    ]
)

# Isolation Forest: Unsupervised learning (finds weird stuff without needing labels)
model = Pipeline([
    ('preprocessor', preprocessor),
    ('classifier', IsolationForest(n_estimators=100, contamination=0.05, random_state=42))
])

# 4. Train the Model
print(">>> Training Isolation Forest...")
model.fit(df)

# 5. Export to ONNX
print(">>> Converting to ONNX format...")

# Define input types for Java
initial_types = [
    ('amount', FloatTensorType([None, 1])),
    ('merchant', StringTensorType([None, 1])),
    ('location', StringTensorType([None, 1]))
]

# We convert ONLY the transform part first, because IsolationForest ONNX support is tricky.
# For MVP, we will simplify: We will export the Preprocessor and run the logic in Java,
# OR we use a simpler model.
#
# BETTER APPROACH FOR MVP:
# Let's train the model, but to keep the Java integration simple, we will export
# a robust pipeline that outputs the "Anomaly Score".

onnx_model = to_onnx(
    model, initial_types=initial_types,
    target_opset=12
)

# 6. Save
with open("argus-ml/models/fraud_model.onnx", "wb") as f:
    f.write(onnx_model.SerializeToString())

print(">>> ✅ Model saved to argus-ml/models/fraud_model.onnx")