// File: src/main/java/com/fintech/core/Trade.java
package com.fintech.core;

public class Trade {
    private String id;
    private String assetClass;
    private double notionalUSD;

    public Trade(String id, String assetClass, double notionalUSD) {
        this.id = id;
        this.assetClass = assetClass;
        this.notionalUSD = notionalUSD;
    }
    public String getId() { return id; }
    public String getAssetClass() { return assetClass; }
    public double getNotionalUSD() { return notionalUSD; }
}