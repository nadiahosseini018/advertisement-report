package com.company.advertisementreport.dao.database;

public class ImpressionQuery {
	public static final String CREATE_TABLE = """
			CREATE TABLE IF NOT EXISTS impressions (
			    id INT AUTO_INCREMENT PRIMARY KEY,
			    uuid_impressions CHAR(36) NOT NULL,
			    app_id INT NOT NULL,
			    advertiser_id INT NOT NULL,
			    country_code VARCHAR(10)
			);
			""";
	public static final String DROP_TABLE = "DROP TABLE IF EXISTS impressions";

	public static final String COUNT = "SELECT COUNT(*) FROM impressions";

	public static final String INSERT = """
			INSERT INTO impressions(uuid_impressions, app_id, advertiser_id, country_code)
			VALUES(?, ?, ?, ?)
			""";

	public static final String SELECT_BY_ID = """
			SELECT id, uuid_impressions, app_id, advertiser_id, country_code
			FROM impressions WHERE id = ?
			""";

	public static final String SELECT_ALL = """
			SELECT id, uuid_impressions, app_id, advertiser_id, country_code
			FROM impressions ORDER BY created_at DESC
			""";

	public static final String UPDATE = """
			UPDATE impressions
			SET uuid_impressions = ?, app_id = ?, advertiser_id = ?, country_code = ?
			WHERE id = ?
			""";

	public static final String DELETE = "DELETE FROM impressions WHERE id = ?";

	public static final String SELECT_BY_APP_ID = """
			SELECT id, uuid_impressions, app_id, advertiser_id, country_code
			FROM impressions WHERE app_id = ?
			""";

	public static final String SELECT_BY_UUID_IMPRESSIONS = """
			SELECT id, uuid_impressions, app_id, advertiser_id, country_code
			FROM impressions WHERE uuid_impressions = ?
			""";

	public static final String SELECT_BY_ADVERTISER_ID = """
			SELECT id, uuid_impressions, app_id, advertiser_id, country_code
			FROM impressions WHERE advertiser_id = ?
			""";

	public static final String SELECT_BY_COUNTRY = """
			SELECT id, uuid_impressions, app_id, advertiser_id, country_code
			FROM impressions WHERE country_code = ?
			""";

}
