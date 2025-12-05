package com.company.advertisementreport.dao.database;

public class ClickQuery {
	public static final String CREATE_TABLE = """
			CREATE TABLE IF NOT EXISTS clicks (
				id INT AUTO_INCREMENT PRIMARY KEY,
			    uuid_impressions CHAR(36) NOT NULL,
			    revenue DOUBLE NOT NULL
			);
			     """;
	public static final String DROP_TABLE = "DROP TABLE IF EXISTS clicks";

	public static final String COUNT = "SELECT COUNT(*) FROM clicks";

	public static final String INSERT = """
			INSERT INTO clicks(uuid_impressions, revenue)
			VALUES(?, ?)
			""";

	public static final String SELECT_BY_ID = """
			SELECT id, uuid_impressions, revenue
			FROM clicks WHERE id = ?
			""";

	public static final String SELECT_ALL = """
			SELECT id, uuid_impressions, revenue
			FROM clicks ORDER BY id DESC
			""";

	public static final String UPDATE = """
			UPDATE clicks
			SET uuid_impressions = ?, revenue = ?
			WHERE id = ?
			""";

	public static final String DELETE = "DELETE FROM clicks WHERE id = ?";

	public static final String SELECT_BY_IMPRESSION_ID = """
			SELECT id uuid_impressions, revenue
			FROM clicks WHERE uuid_impressions = ?
			""";

	public static final String SELECT_WITH_REVENUE_GREATER_THAN = """
			SELECT id uuid_impressions, revenue
			FROM clicks WHERE revenue > ?
			""";

	public static final String SELECT_TOTAL_REVENUE = "SELECT SUM(revenue) FROM clicks";

	public static final String SELECT_AVERAGE_REVENUE = "SELECT AVG(revenue) FROM clicks";
}
