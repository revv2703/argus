package com.argus.api;

import com.argus.service.FraudTopology;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StreamsConfig;
import org.springframework.beans.factory.annotation.Value; // <--- The Import
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.apache.kafka.common.serialization.Serdes;

import java.util.Properties;

@SpringBootApplication
public class ArgusApplication implements CommandLineRunner {

	// Injecting values from application.yml (which come from Env Vars)
	@Value("${argus.kafka.bootstrap-servers}")
	private String bootstrapServers;

	@Value("${argus.kafka.application-id}")
	private String applicationId;

	@Value("${argus.kafka.input-topic}")
	private String inputTopic;

	@Value("${argus.kafka.fraud-topic}")
	private String fraudTopic;

	@Value("${argus.kafka.lake-topic}")
	private String lakeTopic;

	public static void main(String[] args) {
		SpringApplication.run(ArgusApplication.class, args);
	}

	@Override
	public void run(String... args) {
		Properties props = new Properties();
		props.put(StreamsConfig.APPLICATION_ID_CONFIG, applicationId);
		props.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
		props.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.String().getClass());
		props.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, Serdes.String().getClass());

		// Pass the topics to the topology builder
		KafkaStreams streams = new KafkaStreams(
				FraudTopology.build(inputTopic, fraudTopic, lakeTopic),
				props
		);

		streams.start();
		Runtime.getRuntime().addShutdownHook(new Thread(streams::close));
		System.out.println(">>> Argus Sentinel Connected to: " + bootstrapServers);
	}
}