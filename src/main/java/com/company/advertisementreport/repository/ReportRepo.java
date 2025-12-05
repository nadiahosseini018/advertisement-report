package com.company.advertisementreport.repository;

import java.util.List;

import com.company.advertisementreport.dao.ReportDao;
import com.company.advertisementreport.dto.AdvertiserRecommendationDTO;
import com.company.advertisementreport.dto.MetricDTO;

public class ReportRepo {
	private ReportDao reportDao;

	public ReportRepo() {
		reportDao = ReportDao.getInstance();
	}

	public List<MetricDTO> getMetricsByAppAndCountry() {
		return reportDao.getMetricsByAppAndCountry();
	}

	public List<MetricDTO> getMetricsByApp() {
		return reportDao.getMetricsByApp();
	}

	public List<AdvertiserRecommendationDTO> getAdvertiserRecommendation() {
		return reportDao.getAdvertiserRecommendation();
	}
}
