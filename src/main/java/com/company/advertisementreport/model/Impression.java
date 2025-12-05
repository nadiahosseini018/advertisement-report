package com.company.advertisementreport.model;

public class Impression {
	private int id;
	private String uuidImpressions;
	private int appId;
	private int advertiserId;
	private String countryCode;

	public Impression() {
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getUuidImpressions() {
		return uuidImpressions;
	}

	public void setUuidImpressions(String uuidImpressions) {
		this.uuidImpressions = uuidImpressions;
	}

	public int getAppId() {
		return appId;
	}

	public void setAppId(int appId) {
		this.appId = appId;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public int getAdvertiserId() {
		return advertiserId;
	}

	public void setAdvertiserId(int advertiserId) {
		this.advertiserId = advertiserId;
	}

}
