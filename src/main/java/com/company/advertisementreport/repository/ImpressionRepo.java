package com.company.advertisementreport.repository;

import java.util.List;
import java.util.Optional;

import com.company.advertisementreport.dao.ImpressionDao;
import com.company.advertisementreport.model.Impression;

public class ImpressionRepo {
	private ImpressionDao impressionDao;

	public ImpressionRepo() {
		impressionDao = ImpressionDao.getInstance();
	}

	public void save(Impression impression) {
		impressionDao.save(impression);
	}

	public Optional<Impression> findById(int id) {
		return impressionDao.findById(id);
	}

	public List<Impression> findByUUIDImpressions(String UUIDImpressions) {
		return impressionDao.findByUUIDImpressions(UUIDImpressions);
	}

	public List<Impression> findAll() {
		return impressionDao.findAll();
	}

	public boolean update(Impression impression) {
		return impressionDao.update(impression);
	}

	public boolean delete(int id) {
		return impressionDao.delete(id);
	}

	public List<Impression> findByAppId(int appId) {
		return impressionDao.findByAppId(appId);
	}

	public List<Impression> findByAdvertiserId(int advertiserId) {
		return impressionDao.findByAdvertiserId(advertiserId);
	}

	public List<Impression> findByCountryCode(String countryCode) {
		return impressionDao.findByCountryCode(countryCode);
	}

	public long count() {
		return impressionDao.count();
	}
}
