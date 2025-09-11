package com.aegis.aegis.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public class TransactionDTO {
    private String id;
    private String customerId;
    private String cardId;
    private String mcc;
    private String merchant;
    private BigDecimal amount;
    private String currency;
    private String ts; // ISO-8601
    private String deviceId;
    private GeoDTO geo;

    // getters & setters

    public static class GeoDTO {
        private BigDecimal lat;
        private BigDecimal lon;
        private String country;
        // getters & setters
        public BigDecimal getLat() { return lat; }
        public void setLat(BigDecimal lat) { this.lat = lat; }
        public BigDecimal getLon() { return lon; }
        public void setLon(BigDecimal lon) { this.lon = lon; }
        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }
    }

    public TransactionDTO() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getCardId() { return cardId; }
    public void setCardId(String cardId) { this.cardId = cardId; }
    public String getMcc() { return mcc; }
    public void setMcc(String mcc) { this.mcc = mcc; }
    public String getMerchant() { return merchant; }
    public void setMerchant(String merchant) { this.merchant = merchant; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getTs() { return ts; }
    public void setTs(String ts) { this.ts = ts; }
    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    public GeoDTO getGeo() { return geo; }
    public void setGeo(GeoDTO geo) { this.geo = geo; }
}
