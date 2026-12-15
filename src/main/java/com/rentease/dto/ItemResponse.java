package com.rentease.dto;

import com.rentease.entity.Item;

public class ItemResponse {

    private Long id;
    private String title;
    private String description;
    private Double pricePerDay;
    private Double securityDeposit;
    private String imageUrl;
    private boolean available;
    private Long vendorId;
    private String vendorName;
    private Long categoryId;
    private String categoryName;

    public static ItemResponse from(Item item) {
        ItemResponse r = new ItemResponse();
        r.id = item.getId();
        r.title = item.getTitle();
        r.description = item.getDescription();
        r.pricePerDay = item.getPricePerDay();
        r.securityDeposit = item.getSecurityDeposit();
        r.imageUrl = item.getImageUrl();
        r.available = item.isAvailable();
        if (item.getVendor() != null) {
            r.vendorId = item.getVendor().getId();
            r.vendorName = item.getVendor().getName();
        }
        if (item.getCategory() != null) {
            r.categoryId = item.getCategory().getId();
            r.categoryName = item.getCategory().getName();
        }
        return r;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Double getPricePerDay() { return pricePerDay; }
    public Double getSecurityDeposit() { return securityDeposit; }
    public String getImageUrl() { return imageUrl; }
    public boolean isAvailable() { return available; }
    public Long getVendorId() { return vendorId; }
    public String getVendorName() { return vendorName; }
    public Long getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
}