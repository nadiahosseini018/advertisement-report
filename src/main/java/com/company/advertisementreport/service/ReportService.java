package com.company.advertisementreport.service;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.company.advertisementreport.dto.MetricDTO;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ReportService {
	private static final Logger logger = LoggerFactory.getLogger(ReportService.class);

	public ReportService() {
	}

	public static void printMetricsTable(List<MetricDTO> metrics) {
		if (metrics == null || metrics.isEmpty()) {
			System.out.println("No metrics data available.");
			return;
		}

		System.out.println("\n" + "=".repeat(100));
		System.out.println("METRICS REPORT");
		System.out.println("=".repeat(100));
		System.out.printf("%-10s %-15s %-15s %-15s %-15s%n", "App ID", "Country", "Impressions", "Clicks", "Revenue");
		System.out.println("-".repeat(100));

		for (MetricDTO metric : metrics) {
			System.out.printf("%-10d %-15s %-15d %-15d $%-14.2f%n", metric.getAppId(), metric.getCountryCode(),
					metric.getImpressions(), metric.getClicks(), metric.getRevenue());
		}

		System.out.println("=".repeat(100));

		// جمع کل
		long totalImpressions = metrics.stream().mapToLong(MetricDTO::getImpressions).sum();
		long totalClicks = metrics.stream().mapToLong(MetricDTO::getClicks).sum();
		double totalRevenue = metrics.stream().mapToDouble(MetricDTO::getRevenue).sum();

		System.out.printf("%-10s %-15s %-15d %-15d $%-14.2f%n", "TOTAL", "", totalImpressions, totalClicks,
				totalRevenue);
		System.out.println("=".repeat(100));
	}

	public static void exportMetricsTable(String path, List<MetricDTO> metrics) {
		List<Map<String, Object>> out = new ArrayList<>();
		metrics.forEach((m) -> {
			Map<String, Object> rec = new LinkedHashMap<>();
			rec.put("app_id", m.getAppId());
			rec.put("country_code", m.getCountryCode());
			rec.put("impressions", m.getImpressions());
			rec.put("clicks", m.getClicks());
			rec.put("revenue", m.getRevenue());
			out.add(rec);
		});

		out.sort(Comparator.comparing((Map<String, Object> m) -> (Integer) m.get("app_id"))
				.thenComparing(m -> (String) m.get("country_code")));

		ObjectMapper mapper = new ObjectMapper();
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		mapper.configure(JsonParser.Feature.ALLOW_COMMENTS, true);

		try {
			mapper.writerWithDefaultPrettyPrinter().writeValue(Paths.get(path).toFile(), out);
			logger.info("Wrote recommendations to {}", path);
		} catch (IOException e) {
			logger.error("IO error: {}", e.getMessage(), e);
		}
	}

	
	
}
