package com.company.advertisementreport.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.company.advertisementreport.dao.database.ClickQuery;
import com.company.advertisementreport.dao.database.DatabaseManager;
import com.company.advertisementreport.model.Click;

public class ClickDao implements Dao<Click, Integer> {
	private static ClickDao instance;

	private ClickDao() {
		createTable();
	}

	public static ClickDao getInstance() {
		if (instance == null) {
			synchronized (ClickDao.class) {
				if (instance == null) {
					instance = new ClickDao();
				}
			}
		}
		return instance;
	}

	public static void dropTable() {
		DatabaseManager dbManager = DatabaseManager.getInstance();
		try (Connection conn = dbManager.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(ClickQuery.DROP_TABLE)) {
			pstmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException("Failed to Create Table click", e);
		}
	}

	private void createTable() {
		DatabaseManager dbManager = DatabaseManager.getInstance();
		try (Connection conn = dbManager.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(ClickQuery.CREATE_TABLE)) {
			pstmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException("Failed to Create Table click", e);
		}
	}

	public void save(Click click) {
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(ClickQuery.INSERT)) {

			pstmt.setString(1, click.getUuidImpression());
			pstmt.setDouble(2, click.getRevenue());

			pstmt.executeUpdate();

		} catch (SQLException e) {
			throw new RuntimeException("Failed to save click", e);
		}
	}

	public Optional<Click> findById(Integer id) {
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(ClickQuery.SELECT_BY_ID)) {

			pstmt.setInt(1, id);
			ResultSet rs = pstmt.executeQuery();

			if (rs.next()) {
				return Optional.of(mapResultSetToClick(rs));
			}

		} catch (SQLException e) {
			throw new RuntimeException("Failed to find click by id", e);
		}

		return Optional.empty();
	}

	public List<Click> findAll() {
		List<Click> clicks = new ArrayList<>();
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(ClickQuery.SELECT_ALL)) {

			while (rs.next()) {
				clicks.add(mapResultSetToClick(rs));
			}

		} catch (SQLException e) {
			throw new RuntimeException("Failed to find all clicks", e);
		}

		return clicks;
	}

	public boolean update(Click click) {
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(ClickQuery.UPDATE)) {

			pstmt.setString(1, click.getUuidImpression());
			pstmt.setDouble(2, click.getRevenue());
			pstmt.setInt(3, click.getId());

			int rowsAffected = pstmt.executeUpdate();
			return rowsAffected > 0;

		} catch (SQLException e) {
			throw new RuntimeException("Failed to update click", e);
		}
	}

	public boolean delete(Integer id) {
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(ClickQuery.DELETE)) {

			pstmt.setInt(1, id);
			int rowsAffected = pstmt.executeUpdate();
			return rowsAffected > 0;

		} catch (SQLException e) {
			throw new RuntimeException("Failed to delete click", e);
		}
	}

	public List<Click> findByImpressionId(String uuidImpression) {
		List<Click> clicks = new ArrayList<>();
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(ClickQuery.SELECT_BY_IMPRESSION_ID)) {

			pstmt.setString(1, uuidImpression);
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				clicks.add(mapResultSetToClick(rs));
			}

		} catch (SQLException e) {
			throw new RuntimeException("Failed to find clicks by impression id", e);
		}

		return clicks;
	}

	public List<Click> findWithRevenueGreaterThan(double minRevenue) {
		List<Click> clicks = new ArrayList<>();
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(ClickQuery.SELECT_WITH_REVENUE_GREATER_THAN)) {

			pstmt.setDouble(1, minRevenue);
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				clicks.add(mapResultSetToClick(rs));
			}

		} catch (SQLException e) {
			throw new RuntimeException("Failed to find clicks with revenue greater than", e);
		}

		return clicks;
	}

	public double getTotalRevenue() {
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(ClickQuery.SELECT_TOTAL_REVENUE)) {

			if (rs.next()) {
				return rs.getDouble(1);
			}

		} catch (SQLException e) {
			throw new RuntimeException("Failed to get total revenue", e);
		}

		return 0.0;
	}

	public double getAverageRevenue() {
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(ClickQuery.SELECT_AVERAGE_REVENUE)) {

			if (rs.next()) {
				return rs.getDouble(1);
			}

		} catch (SQLException e) {
			throw new RuntimeException("Failed to get average revenue", e);
		}

		return 0.0;
	}

	private Click mapResultSetToClick(ResultSet rs) throws SQLException {
		Click click = new Click();
		click.setId(rs.getInt("id"));
		click.setUuidImpression(rs.getString("uuid_impressions"));
		click.setRevenue(rs.getDouble("revenue"));
		return click;
	}

	public long count() {
		DatabaseManager dbManager = DatabaseManager.getInstance();

		try (Connection conn = dbManager.getConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(ClickQuery.COUNT)) {

			if (rs.next()) {
				return rs.getLong(1);
			}

		} catch (SQLException e) {
			throw new RuntimeException("Failed to count clicks", e);
		}

		return 0;
	}
}
