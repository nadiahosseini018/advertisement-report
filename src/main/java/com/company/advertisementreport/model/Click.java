package com.company.advertisementreport.model;

public class Click {
	private int id;
	private String uuidImpression;
	private double revenue;

	public Click() {
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}


	public String getUuidImpression() {
		return uuidImpression;
	}

	public void setUuidImpression(String uuidImpression) {
		this.uuidImpression = uuidImpression;
	}

	public double getRevenue() {
		return revenue;
	}

	public void setRevenue(double revenue) {
		this.revenue = revenue;
	}

}
