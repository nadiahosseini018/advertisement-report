package com.company.advertisementreport.dto;

import java.util.List;

public class AdvertiserRecommendationDTO {
	private int appId;
	private String countryCode;
	private List<Integer> recommendedAdvertiserIds;

	public AdvertiserRecommendationDTO() {
	}

	public AdvertiserRecommendationDTO(int appId, String countryCode, List<Integer> recommendedAdvertiserIds) {
		this.appId = appId;
		this.countryCode = countryCode;
		this.recommendedAdvertiserIds = recommendedAdvertiserIds;
	}

	// Getters and Setters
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

	public List<Integer> getRecommendedAdvertiserIds() {
		return recommendedAdvertiserIds;
	}

	public void setRecommendedAdvertiserIds(List<Integer> recommendedAdvertiserIds) {
		this.recommendedAdvertiserIds = recommendedAdvertiserIds;
	}

	@Override
	public String toString() {
		return String.format("AdvertiserRecommendationDTO{appId=%d, countryCode='%s', " + "advertisers=%s}", appId,
				countryCode, recommendedAdvertiserIds);
	}
}