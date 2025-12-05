package com.company.advertisementreport.dao.database;

public class ReportQuery {
	public static final String METRICS_BY_APP_AND_COUNTRY = """
			SELECT
			    i.app_id as app_id,
			    i.country_code,
			    COUNT(DISTINCT i.id) as impressions,
			    COUNT(DISTINCT c.id) as clicks,
			    COALESCE(SUM(c.revenue), 0) as revenue
			FROM impressions i
			LEFT JOIN clicks c ON i.UUID_IMPRESSIONS  = c.UUID_IMPRESSIONS 
			GROUP BY i.app_id, i.country_code
			ORDER BY i.app_id, i.country_code
			""";

	public static final String METRICS_BY_APP = """
			SELECT
			    i.app_id,
			    COUNT(DISTINCT i.id) as impressions,
			    COUNT(DISTINCT c.id) as clicks,
			    COALESCE(SUM(c.revenue), 0) as revenue
			FROM impressions i
			LEFT JOIN clicks c ON i.UUID_IMPRESSIONS  = c.UUID_IMPRESSIONS 
			GROUP BY i.app_id
			ORDER BY i.app_id
			""";

	public static final String TOP_APPS_BY_REVENUE = """
			SELECT
			    i.app_id,
			    'ALL' as country_code,
			    COUNT(DISTINCT i.id) as impressions,
			    COUNT(DISTINCT c.id) as clicks,
			    COALESCE(SUM(c.revenue), 0) as revenue
			FROM impressions i
			LEFT JOIN clicks c ON i.UUID_IMPRESSIONS  = c.UUID_IMPRESSIONS 
			GROUP BY i.app_id
			ORDER BY revenue DESC
			LIMIT ?
			""";

	public static final String TOP_COUNTRIES_BY_REVENUE = """
			SELECT
			    i.country_code,
			    0 as app_id,
			    COUNT(DISTINCT i.id) as impressions,
			    COUNT(DISTINCT c.id) as clicks,
			    COALESCE(SUM(c.revenue), 0) as revenue
			FROM impressions i
			LEFT JOIN clicks c ON i.UUID_IMPRESSIONS  = c.UUID_IMPRESSIONS 
			GROUP BY i.country_code
			ORDER BY revenue DESC
			LIMIT ?
			""";
	
	public static final String ADVERTISER_RECOMMENDATION_JOIN = """
			SELECT 
			    i.app_id,
			    i.country_code,
			    i.advertiser_id,
			    COUNT(DISTINCT i.uuid_impressions) AS imp_count,
			    COALESCE(SUM(c.revenue), 0) AS total_rev
			FROM impressions i
			LEFT JOIN clicks c ON i.uuid_impressions = c.uuid_impressions
			WHERE i.country_code IS NOT NULL
			GROUP BY i.app_id, i.country_code, i.advertiser_id
			""";

}
