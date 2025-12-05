package com.company.advertisementreport.dto;

public class MetricDTO {
    private int appId;
    private String countryCode;
    private long impressions;
    private long clicks;
    private double revenue;
    
    public MetricDTO() {}
    
    public MetricDTO(int appId, String countryCode, long impressions, long clicks, double revenue) {
        this.appId = appId;
        this.countryCode = countryCode;
        this.impressions = impressions;
        this.clicks = clicks;
        this.revenue = revenue;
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
    
    public long getImpressions() {
        return impressions;
    }
    
    public void setImpressions(long impressions) {
        this.impressions = impressions;
    }
    
    public long getClicks() {
        return clicks;
    }
    
    public void setClicks(long clicks) {
        this.clicks = clicks;
    }
    
    public double getRevenue() {
        return revenue;
    }
    
    public void setRevenue(double revenue) {
        this.revenue = revenue;
    }
    
    @Override
    public String toString() {
        return String.format(
            "MetricDTO{appId=%d, countryCode='%s', impressions=%d, clicks=%d, revenue=%.2f}",
            appId, countryCode, impressions, clicks, revenue
        );
    }
}