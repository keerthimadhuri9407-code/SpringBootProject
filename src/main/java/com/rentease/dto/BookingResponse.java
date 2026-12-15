package com.rentease.dto;

import com.rentease.entity.Booking;
import java.time.LocalDate;

public class BookingResponse {

    private Long id;
    private Long itemId;
    private String itemTitle;
    private Double pricePerDay;
    private String vendorName;
    private String customerName;
    private String customerPhone;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double totalAmount;
    private String status;

    public static BookingResponse from(Booking b) {
        BookingResponse r = new BookingResponse();
        r.id = b.getId();
        r.itemId = b.getItem().getId();
        r.itemTitle = b.getItem().getTitle();
        r.pricePerDay = b.getItem().getPricePerDay();
        r.vendorName = b.getItem().getVendor().getName();
        r.customerName = b.getCustomer().getName();
        r.customerPhone = b.getCustomer().getPhone();
        r.startDate = b.getStartDate();
        r.endDate = b.getEndDate();
        r.totalAmount = b.getTotalAmount();
        r.status = b.getStatus().name();
        return r;
    }

    public Long getId() { return id; }
    public Long getItemId() { return itemId; }
    public String getItemTitle() { return itemTitle; }
    public Double getPricePerDay() { return pricePerDay; }
    public String getVendorName() { return vendorName; }
    public String getCustomerName() { return customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public Double getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
}