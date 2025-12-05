package com.company.advertisementreport.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.company.advertisementreport.dao.database.DatabaseManager;
import com.company.advertisementreport.dao.database.ReportQuery;
import com.company.advertisementreport.dto.AdvertiserRecommendationDTO;
import com.company.advertisementreport.dto.MetricDTO;

public class ReportDao {
	private static ReportDao instance;

	private ReportDao() {
	}

	public static ReportDao getInstance() {
		if (instance == null) {
			synchronized (ReportDao.class) {
				if (instance == null) {
					instance = new ReportDao();
				}
			}
		}
		return instance;
	}

	public List<MetricDTO> getMetricsByAppAndCountry() {
		List<MetricDTO> metricDTOs = new ArrayList<>();
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(ReportQuery.METRICS_BY_APP_AND_COUNTRY)) {

			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				metricDTOs.add(mapResultSetToMetricDTO(rs));
			}

		} catch (SQLException e) {
			throw new RuntimeException("Failed to find impression by id", e);
		}

		return metricDTOs;
	}

	public List<MetricDTO> getMetricsByApp() {
		List<MetricDTO> metricDTOs = new ArrayList<>();
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(ReportQuery.METRICS_BY_APP)) {

			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				metricDTOs.add(mapResultSetToMetricDTO(rs));
			}

		} catch (SQLException e) {
			throw new RuntimeException("Failed to find impression by id", e);
		}

		return metricDTOs;
	}

	public List<AdvertiserRecommendationDTO> getAdvertiserRecommendation() {
		record AdvertiserData(int advertiserId, double rpm) {
		}
		DatabaseManager dbManager = DatabaseManager.getInstance();
		try (Connection conn = dbManager.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(ReportQuery.ADVERTISER_RECOMMENDATION_JOIN)) {

			ResultSet rs = pstmt.executeQuery();

			Map<String, List<AdvertiserData>> groupedData = new HashMap<>();
			while (rs.next()) {
				int appId = rs.getInt("app_id");
				String countryCode = rs.getString("country_code");
				int advertiserId = rs.getInt("advertiser_id");
				long impressions = rs.getLong("imp_count");
				double revenue = rs.getDouble("total_rev");

				String key = appId + "|" + countryCode;
				double rpm = impressions > 0 ? revenue / impressions : 0;

				groupedData.computeIfAbsent(key, k -> new ArrayList<>()).add(new AdvertiserData(advertiserId, rpm));
			}
			return groupedData.entrySet().stream().map(entry -> {
				String[] keys = entry.getKey().split("\\|");
				int appId = Integer.parseInt(keys[0]);
				String countryCode = keys[1];

				List<Integer> topAdvertisers = entry.getValue().stream()
						.sorted(Comparator.comparingDouble(AdvertiserData::rpm).reversed()).limit(5)
						.map(AdvertiserData::advertiserId).collect(Collectors.toList());

				return new AdvertiserRecommendationDTO(appId, countryCode, topAdvertisers);
			}).sorted(Comparator.comparing(AdvertiserRecommendationDTO::getAppId)
					.thenComparing(AdvertiserRecommendationDTO::getCountryCode)).collect(Collectors.toList());
		} catch (SQLException e) {
			throw new RuntimeException("Failed to find impression by id", e);
		}
	}

	private MetricDTO mapResultSetToMetricDTO(ResultSet rs) throws SQLException {
		MetricDTO metricDTO = new MetricDTO();
		metricDTO.setAppId(rs.getInt("app_id"));
		metricDTO.setCountryCode(rs.getString("country_code"));
		metricDTO.setImpressions(rs.getLong("impressions"));
		metricDTO.setClicks(rs.getLong("clicks"));
		metricDTO.setRevenue(rs.getDouble("revenue"));
		return metricDTO;
	}

}
