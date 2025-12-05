package com.company.advertisementreport;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.company.advertisementreport.model.Click;
import com.company.advertisementreport.model.Impression;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Main {
	private static final Logger logger = LoggerFactory.getLogger(Main.class);

	@SuppressWarnings("deprecation")
	public static void main(String[] args) throws IOException {

		Options options = new Options();
		options.addOption(Option.builder("i").longOpt("impressions").hasArg().required(true)
				.desc("Comma-separated impression JSON files").build());
		options.addOption(Option.builder("c").longOpt("clicks").hasArg().required(true)
				.desc("Comma-separated click JSON files").build());
		options.addOption(Option.builder().longOpt("out-metrics").hasArg().required(false)
				.desc("Output metrics file (default: metrics.json)").build());
		options.addOption(Option.builder().longOpt("out-recomm").hasArg().required(false)
				.desc("Output recommendations file (default: recommendations.json)").build());

		CommandLineParser parser = new DefaultParser();
		CommandLine cmd;
		try {
			cmd = parser.parse(options, args);
		} catch (ParseException e) {
			System.err.println("Argument parse error: " + e.getMessage());
			new HelpFormatter().printHelp("ads-analytics", options);
			return;
		}

		String impressionsArg = cmd.getOptionValue("impressions");
		String clicksArg = cmd.getOptionValue("clicks");
		String outMetrics = cmd.getOptionValue("out-metrics", "metrics.json");
		String outRecomm = cmd.getOptionValue("out-recomm", "recommendations.json");

		List<Path> impressionFiles = Arrays.stream(impressionsArg.split(",")).map(String::trim)
				.filter(s -> !s.isEmpty()).map(Paths::get).collect(Collectors.toList());
		List<Path> clickFiles = Arrays.stream(clicksArg.split(",")).map(String::trim).filter(s -> !s.isEmpty())
				.map(Paths::get).collect(Collectors.toList());

		ObjectMapper mapper = new ObjectMapper();
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		mapper.configure(JsonParser.Feature.ALLOW_COMMENTS, true);

		DataProcessor processor = new DataProcessor(mapper);

		try {
			processor.loadImpressions(impressionFiles);
			processor.loadClicks(clickFiles);
			processor.computeAndWriteMetrics(Paths.get(outMetrics), mapper);
			processor.computeAndWriteRecommendations(Paths.get(outRecomm), mapper);
			logger.info("Done. Metrics -> {}, Recommendations -> {}", outMetrics, outRecomm);
		} catch (IOException e) {
			logger.error("IO error: {}", e.getMessage(), e);
		}
	}

	// -------------------------
	// DataProcessor: main logic
	// -------------------------
	static class DataProcessor {
		private final ObjectMapper mapper;

		// impressionId -> Impression
		private final Map<String, Impression> impressionsById = new HashMap<>();

		// key (appId, country) -> aggregated metrics
		private final Map<Key, Aggregate> aggregates = new HashMap<>();

		// key -> advertiserId -> AdvertiserStat (impressionCount, revenue)
		private final Map<Key, Map<Integer, AdvertiserStat>> advertiserStats = new HashMap<>();

		DataProcessor(ObjectMapper mapper) {
			this.mapper = mapper;
		}

		void loadImpressions(List<Path> files) throws IOException {
			for (Path p : files) {
				if (!Files.exists(p)) {
					logger.warn("Impression file not found: {}", p);
					continue;
				}
				logger.info("Reading impressions from {}", p);
				JsonNode root = mapper.readTree(p.toFile());
				if (root.isArray()) {
					for (JsonNode node : root) {
						try {
							Impression imp = parseImpressionNode(node);
							if (imp == null)
								continue;
							impressionsById.put(imp.getUuidImpressions(), imp);

							Key key = new Key(imp.getAppId(), imp.getCountryCode());
							aggregates.computeIfAbsent(key, k -> new Aggregate()).impressions++;
							// update advertiser impression count
							advertiserStats.computeIfAbsent(key, k -> new HashMap<>());
							Map<Integer, AdvertiserStat> advMap = advertiserStats.get(key);
							advMap.computeIfAbsent(imp.getAdvertiserId(), a -> new AdvertiserStat()).impressionCount++;
						} catch (Exception ex) {
							logger.warn("Skipping malformed impression node: {} ; error: {}", node.toString(),
									ex.getMessage());
						}
					}
				} else {
					logger.warn("Impression file {} root is not array; skipping", p);
				}
			}
			logger.info("Loaded {} impressions", impressionsById.size());
		}

		private Impression parseImpressionNode(JsonNode node) {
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

		void loadClicks(List<Path> files) throws IOException {
			for (Path p : files) {
				if (!Files.exists(p)) {
					logger.warn("Click file not found: {}", p);
					continue;
				}
				logger.info("Reading clicks from {}", p);
				JsonNode root = mapper.readTree(p.toFile());
				if (root.isArray()) {
					for (JsonNode node : root) {
						try {
							Click click = parseClickNode(node);
							if (click == null)
								continue;
							// find impression
							Impression imp = impressionsById.get(click.getUuidImpression());
							if (imp == null) {
								logger.warn("Click references unknown impression_id: {}, skipping",
										click.getUuidImpression());
								continue;
							}
							Key key = new Key(imp.getAppId(), imp.getCountryCode());
							Aggregate agg = aggregates.computeIfAbsent(key, k -> new Aggregate());
							agg.clicks++;
							agg.revenue += click.getRevenue();

							// update advertiser revenue
							advertiserStats.computeIfAbsent(key, k -> new HashMap<>());
							Map<Integer, AdvertiserStat> advMap = advertiserStats.get(key);
							AdvertiserStat stat = advMap.computeIfAbsent(imp.getAdvertiserId(),
									a -> new AdvertiserStat());
							stat.revenue += click.getRevenue();
						} catch (Exception ex) {
							logger.warn("Skipping malformed click node: {} ; error: {}", node.toString(),
									ex.getMessage());
						}
					}
				} else {
					logger.warn("Click file {} root is not array; skipping", p);
				}
			}
			logger.info("Processed clicks, total aggregates keys: {}", aggregates.size());
		}

		private Click parseClickNode(JsonNode node) {
			if (!node.hasNonNull("impression_id") || !node.hasNonNull("revenue")) {
				logger.warn("Click missing required fields: {}", node.toString());
				return null;
			}
			Click c = new Click();
			c.setUuidImpression(node.get("impression_id").asText());
			try {
				c.setRevenue(node.get("revenue").asDouble());
			} catch (Exception ex) {
				logger.warn("Invalid revenue in click: {}", node.toString());
				return null;
			}
			return c;
		}

		void computeAndWriteMetrics(Path output, ObjectMapper mapper) throws IOException {
			List<Map<String, Object>> out = new ArrayList<>();
			for (Map.Entry<Key, Aggregate> e : aggregates.entrySet()) {
				Key k = e.getKey();
				Aggregate a = e.getValue();
				Map<String, Object> rec = new LinkedHashMap<>();
				rec.put("app_id", k.appId);
				rec.put("country_code", k.countryCode);
				rec.put("impressions", a.impressions);
				rec.put("clicks", a.clicks);
				// round revenue to 6 decimals (just in case)
				rec.put("revenue", Math.round(a.revenue * 1_000_000d) / 1_000_000d);
				out.add(rec);
			}
			// optional: sort output by app_id then country
			out.sort(Comparator.comparing((Map<String, Object> m) -> (Integer) m.get("app_id"))
					.thenComparing(m -> (String) m.get("country_code")));
			mapper.writerWithDefaultPrettyPrinter().writeValue(output.toFile(), out);
			logger.info("Wrote metrics to {}", output);
		}

		void computeAndWriteRecommendations(Path output, ObjectMapper mapper) throws IOException {
			List<Map<String, Object>> out = new ArrayList<>();
			for (Key key : advertiserStats.keySet()) {
				Map<Integer, AdvertiserStat> advMap = advertiserStats.get(key);
				// compute rate = revenue / impressions_for_advertiser
				List<Map.Entry<Integer, Double>> rates = new ArrayList<>();
				for (Map.Entry<Integer, AdvertiserStat> e : advMap.entrySet()) {
					int advId = e.getKey();
					AdvertiserStat st = e.getValue();
					double rate;
					if (st.impressionCount <= 0) {
						rate = 0.0;
					} else {
						rate = st.revenue / (double) st.impressionCount;
					}
					rates.add(Map.entry(advId, rate));
				}
				// sort by rate desc, then advertiser id asc
				List<Integer> top = rates.stream().sorted((a, b) -> {
					int cmp = Double.compare(b.getValue(), a.getValue());
					if (cmp != 0)
						return cmp;
					return Integer.compare(a.getKey(), b.getKey());
				}).limit(5).map(Map.Entry::getKey).collect(Collectors.toList());

				Map<String, Object> rec = new LinkedHashMap<>();
				rec.put("app_id", key.appId);
				rec.put("country_code", key.countryCode);
				rec.put("recommended_advertiser_ids", top);
				out.add(rec);
			}

			// sort for stable output
			out.sort(Comparator.comparing((Map<String, Object> m) -> (Integer) m.get("app_id"))
					.thenComparing(m -> (String) m.get("country_code")));

			mapper.writerWithDefaultPrettyPrinter().writeValue(output.toFile(), out);
			logger.info("Wrote recommendations to {}", output);
		}
	}

	// -------------------------
	//  helpers
	// -------------------------
	static class Key {
		public final int appId;
		public final String countryCode;

		public Key(int appId, String countryCode) {
			this.appId = appId;
			this.countryCode = countryCode;
		}

		@Override
		public boolean equals(Object o) {
			if (this == o)
				return true;
			if (o == null || getClass() != o.getClass())
				return false;
			Key key = (Key) o;
			return appId == key.appId && Objects.equals(countryCode, key.countryCode);
		}

		@Override
		public int hashCode() {
			return Objects.hash(appId, countryCode);
		}
	}

	static class Aggregate {
		public long impressions = 0;
		public long clicks = 0;
		public double revenue = 0.0;
	}

	static class AdvertiserStat {
		public long impressionCount = 0;
		public double revenue = 0.0;
	}
}
