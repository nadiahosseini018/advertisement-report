package com.company.advertisementreport.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.company.advertisementreport.dao.database.DatabaseManager;
import com.company.advertisementreport.dao.database.ImpressionQuery;
import com.company.advertisementreport.model.Impression;

public class ImpressionDao implements Dao<Impression, Integer> {
	private static ImpressionDao instance;

	private ImpressionDao() {
		createTable();
	}

	public static ImpressionDao getInstance() {
		if (instance == null) {
			synchronized (ImpressionDao.class) {
				if (instance == null) {
					instance = new ImpressionDao();
				}
			}
		}
		return instance;
	}

	public static void dropTable() {
		DatabaseManager dbManager = DatabaseManager.getInstance();
		try (Connection conn = dbManager.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(ImpressionQuery.DROP_TABLE)) {
			pstmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException("Failed to Craete Table impression", e);
		}
	}

	private void createTable() {
		DatabaseManager dbManager = DatabaseManager.getInstance();
		try (Connection conn = dbManager.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(ImpressionQuery.CREATE_TABLE)) {
			pstmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException("Failed to Craete Table impression", e);
		}
	}

	public void save(Impression impression) {
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(ImpressionQuery.INSERT)) {

			pstmt.setString(1, impression.getUuidImpressions());
			pstmt.setInt(2, impression.getAppId());
			pstmt.setInt(3, impression.getAdvertiserId());
			pstmt.setString(4, impression.getCountryCode());

			pstmt.executeUpdate();

		} catch (SQLException e) {
			throw new RuntimeException("Failed to save impression", e);
		}
	}

	public Optional<Impression> findById(Integer id) {
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(ImpressionQuery.SELECT_BY_ID)) {

			pstmt.setInt(1, id);
			ResultSet rs = pstmt.executeQuery();

			if (rs.next()) {
				return Optional.of(mapResultSetToImpression(rs));
			}

		} catch (SQLException e) {
			throw new RuntimeException("Failed to find impression by id", e);
		}

		return Optional.empty();
	}

	public List<Impression> findAll() {
		List<Impression> impressions = new ArrayList<>();
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(ImpressionQuery.SELECT_ALL)) {

			while (rs.next()) {
				impressions.add(mapResultSetToImpression(rs));
			}

		} catch (SQLException e) {
			throw new RuntimeException("Failed to find all impressions", e);
		}

		return impressions;
	}

	public boolean update(Impression impression) {
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(ImpressionQuery.UPDATE)) {

			pstmt.setString(1, impression.getUuidImpressions());
			pstmt.setInt(2, impression.getAppId());
			pstmt.setInt(3, impression.getAdvertiserId());
			pstmt.setString(4, impression.getCountryCode());
			pstmt.setInt(5, impression.getId());

			int rowsAffected = pstmt.executeUpdate();
			return rowsAffected > 0;

		} catch (SQLException e) {
			throw new RuntimeException("Failed to update impression", e);
		}
	}

	public boolean delete(Integer id) {
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(ImpressionQuery.DELETE)) {

			pstmt.setInt(1, id);
			int rowsAffected = pstmt.executeUpdate();
			return rowsAffected > 0;

		} catch (SQLException e) {
			throw new RuntimeException("Failed to delete impression", e);
		}
	}

	public List<Impression> findByAppId(int appId) {
		return findByParameter(ImpressionQuery.SELECT_BY_APP_ID, appId);
	}

	public List<Impression> findByUUIDImpressions(String UUIDImpressions) {
		return findByParameter(ImpressionQuery.SELECT_BY_UUID_IMPRESSIONS, UUIDImpressions);
	}

	public List<Impression> findByAdvertiserId(int advertiserId) {
		return findByParameter(ImpressionQuery.SELECT_BY_ADVERTISER_ID, advertiserId);
	}

	public List<Impression> findByCountryCode(String countryCode) {
		return findByParameter(ImpressionQuery.SELECT_BY_COUNTRY, countryCode);
	}

	private List<Impression> findByParameter(String query, Object parameter) {
		List<Impression> impressions = new ArrayList<>();
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(query)) {

			if (parameter instanceof Integer) {
				pstmt.setInt(1, (Integer) parameter);
			} else {
				pstmt.setString(1, (String) parameter);
			}

			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				impressions.add(mapResultSetToImpression(rs));
			}

		} catch (SQLException e) {
			throw new RuntimeException("Failed to find impressions by parameter", e);
		}

		return impressions;
	}

	private Impression mapResultSetToImpression(ResultSet rs) throws SQLException {
		Impression impression = new Impression();
		impression.setId(rs.getInt("id"));
		impression.setUuidImpressions(rs.getString("uuid_impressions"));
		impression.setAppId(rs.getInt("app_id"));
		impression.setAdvertiserId(rs.getInt("advertiser_id"));
		impression.setCountryCode(rs.getString("country_code"));
		return impression;
	}

	public long count() {
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(ImpressionQuery.COUNT)) {

			if (rs.next()) {
				return rs.getLong(1);
			}

		} catch (SQLException e) {
			throw new RuntimeException("Failed to count impressions", e);
		}

		return 0;
	}
}
