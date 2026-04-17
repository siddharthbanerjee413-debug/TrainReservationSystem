package com.trainreservation.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;

public class Booking {
    private String pnr;
    private Long user_id;
    private Long train_id;
    private LocalDate journey_date;
    private String class_type;
    private BigDecimal total_fare;
    private String booking_status;
    private Timestamp booked_at;

    public Booking() {
    }

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }

    public Long getUser_id() {
        return user_id;
    }

    public void setUser_id(Long user_id) {
        this.user_id = user_id;
    }

    public Long getTrain_id() {
        return train_id;
    }

    public void setTrain_id(Long train_id) {
        this.train_id = train_id;
    }

    public LocalDate getJourney_date() {
        return journey_date;
    }

    public void setJourney_date(LocalDate journey_date) {
        this.journey_date = journey_date;
    }

    public String getClass_type() {
        return class_type;
    }

    public void setClass_type(String class_type) {
        this.class_type = class_type;
    }

    public BigDecimal getTotal_fare() {
        return total_fare;
    }

    public void setTotal_fare(BigDecimal total_fare) {
        this.total_fare = total_fare;
    }

    public String getBooking_status() {
        return booking_status;
    }

    public void setBooking_status(String booking_status) {
        this.booking_status = booking_status;
    }

    public Timestamp getBooked_at() {
        return booked_at;
    }

    public void setBooked_at(Timestamp booked_at) {
        this.booked_at = booked_at;
    }
}

