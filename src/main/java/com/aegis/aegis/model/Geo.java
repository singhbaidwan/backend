package com.aegis.aegis.model;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

@Embeddable
public class Geo {
    private BigDecimal lat;
    private BigDecimal lon;
    private String country;

    public Geo() {}

    public Geo(BigDecimal lat, BigDecimal lon, String country) {
        this.lat = lat;
        this.lon = lon;
        this.country = country;
    }
    // getters / setters
    public BigDecimal getLat() { return lat; }
    public void setLat(BigDecimal lat) { this.lat = lat; }
    public BigDecimal getLon() { return lon; }
    public void setLon(BigDecimal lon) { this.lon = lon; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
}

