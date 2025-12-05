package com.company.advertisementreport.repository;

import java.util.List;
import java.util.Optional;

import com.company.advertisementreport.dao.ClickDao;
import com.company.advertisementreport.model.Click;

public class ClickRepo {
	private ClickDao clickDao;

	// public ClickRepo(Dao<E, ID> dao) {
//	}
	public ClickRepo() {
		clickDao = ClickDao.getInstance();
	}

	public void save(Click click) {
		clickDao.save(click);
	}

	public Optional<Click> findById(int id) {
		return clickDao.findById(id);
	}

	public List<Click> findAll() {
		return clickDao.findAll();
	}

	public boolean update(Click click) {
		return clickDao.update(click);
	}

	public boolean delete(int id) {
		return clickDao.delete(id);
	}

	public List<Click> findByImpressionId(String impressionId) {
		return clickDao.findByImpressionId(impressionId);
	}

	public List<Click> findWithRevenueGreaterThan(double minRevenue) {
		return clickDao.findWithRevenueGreaterThan(minRevenue);
	}

	public double getTotalRevenue() {
		return clickDao.getTotalRevenue();
	}

	public double getAverageRevenue() {
		return clickDao.getAverageRevenue();
	}

	public long count() {
		return clickDao.count();
	}

}
