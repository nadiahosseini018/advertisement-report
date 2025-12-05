package com.company.advertisementreport.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.company.advertisementreport.model.Click;
import com.company.advertisementreport.model.Impression;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class LoadJsonFromFile {
	private static final Logger logger = LoggerFactory.getLogger(LoadJsonFromFile.class);

	public static List<Impression> loadImpressions(String impressionsPath) throws IOException {
		List<Impression> result = new ArrayList<>();

		ObjectMapper mapper = new ObjectMapper();
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		mapper.configure(JsonParser.Feature.ALLOW_COMMENTS, true);

		List<Path> impressionFiles = Arrays.stream(impressionsPath.split(",")).map(String::trim)
				.filter(s -> !s.isEmpty()).map(Paths::get).collect(Collectors.toList());

		for (Path p : impressionFiles) {
			if (!Files.exists(p)) {
				logger.warn("Impression file not found: {}", p);
				continue;
			}
			logger.info("Reading impressions from {}", p);
			JsonNode root = mapper.readTree(p.toFile());
			if (!root.isArray()) {
				logger.warn("Impression file {} root is not array; skipping", p);
			}

			for (JsonNode node : root) {
				try {
					Impression imp = parseImpressionNode(node);
					if (imp == null)
						continue;
					result.add(imp);
				} catch (Exception ex) {
					logger.warn("Skipping malformed impression node: {} ; error: {}", node.toString(), ex.getMessage());
				}
			}

		}
		return result;
	}

	private static Impression parseImpressionNode(JsonNode node) {
		if (!node.hasNonNull("id") || !node.hasNonNull("app_id") || !node.hasNonNull("country_code")
				|| !node.hasNonNull("advertiser_id")) {
			logger.warn("Impression missing required fields: {}", node.toString());
			return null;
		}
		Impression imp = new Impression();
		imp.setUuidImpressions(node.get("id").asText());
		imp.setAppId(node.get("app_id").asInt());
		imp.setCountryCode(node.get("country_code").asText());
		imp.setAdvertiserId(node.get("advertiser_id").asInt());
		return imp;
	}

	public static List<Click> loadClicks(String clickPath) throws IOException {
		List<Click> result = new ArrayList<>();
		ObjectMapper mapper = new ObjectMapper();
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		mapper.configure(JsonParser.Feature.ALLOW_COMMENTS, true);

		List<Path> clickFiles = Arrays.stream(clickPath.split(",")).map(String::trim).filter(s -> !s.isEmpty())
				.map(Paths::get).collect(Collectors.toList());

		for (Path p : clickFiles) {
			if (!Files.exists(p)) {
				logger.warn("Click file not found: {}", p);
				continue;
			}
			logger.info("Reading Click from {}", p);
			JsonNode root = mapper.readTree(p.toFile());
			if (!root.isArray()) {
				logger.warn("Click file {} root is not array; skipping", p);
			}
			for (JsonNode node : root) {
				try {
					Click imp = parseClickNode(node);
					if (imp == null)
						continue;
					result.add(imp);
				} catch (Exception ex) {
					logger.warn("Skipping malformed impression node: {} ; error: {}", node.toString(), ex.getMessage());
				}
			}
		}
		return result;
	}
	private static Click parseClickNode(JsonNode node) {
		if (!node.hasNonNull("impression_id") || !node.hasNonNull("revenue")) {
			logger.warn("Impression missing required fields: {}", node.toString());
			return null;
		}
		Click imp = new Click();
		imp.setUuidImpression(node.get("impression_id").asText());
		imp.setRevenue(node.get("revenue").asInt());
		return imp;
	}

}
