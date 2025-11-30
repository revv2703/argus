package com.argus.service;

import com.argus.core.DebeziumEvent;
import com.argus.core.Transaction;
import com.argus.service.ml.FraudInferenceService;
import com.argus.service.serde.JsonSerde;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Produced;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FraudTopology {

    private static final Logger logger = LoggerFactory.getLogger(FraudTopology.class);

    public static Topology build(String inputTopic, String fraudOutputTopic, String lakeTopic) {
        StreamsBuilder builder = new StreamsBuilder();
        ObjectMapper jsonMapper = new ObjectMapper();

        FraudInferenceService mlEngine = new FraudInferenceService();

        KStream<String, String> rawStream = builder.stream(inputTopic, Consumed.with(Serdes.String(), Serdes.String()));

        KStream<String, Transaction> validTransactions = rawStream.mapValues(json -> {
                    try {
                        return jsonMapper.readValue(json, DebeziumEvent.class).after;
                    } catch (Exception e) { return null; }
                })
                .filter((k, v) -> v != null);

        validTransactions.to(lakeTopic, Produced.with(Serdes.String(), new JsonSerde<>(Transaction.class)));

        validTransactions
                .filter((key, txn) -> {
                    boolean isFraud = mlEngine.isFraud(txn);

                    if (isFraud) {
                        logger.info("ML SAYS FRAUD: " + txn);
                    }
                    return isFraud;
                })
                .to(fraudOutputTopic, Produced.with(Serdes.String(), new JsonSerde<>(Transaction.class)));

        return builder.build();
    }
}