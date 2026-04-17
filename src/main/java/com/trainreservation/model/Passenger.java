package com.trainreservation.model;

public class Passenger {
    private Long passenger_id;
    private String pnr;
    private String name;
    private int age;
    private String gender;
    private String berth_preference;
    private boolean is_senior_citizen;
    private boolean is_disabled;
    private Long allotted_berth_id;
    private String allotted_status;

    public Passenger() {
    }

    public Long getPassenger_id() {
        return passenger_id;
    }

    public void setPassenger_id(Long passenger_id) {
        this.passenger_id = passenger_id;
    }

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getBerth_preference() {
        return berth_preference;
    }

    public void setBerth_preference(String berth_preference) {
        this.berth_preference = berth_preference;
    }

    public boolean isIs_senior_citizen() {
        return is_senior_citizen;
    }

    public void setIs_senior_citizen(boolean is_senior_citizen) {
        this.is_senior_citizen = is_senior_citizen;
    }

    public boolean isIs_disabled() {
        return is_disabled;
    }

    public void setIs_disabled(boolean is_disabled) {
        this.is_disabled = is_disabled;
    }

    public Long getAllotted_berth_id() {
        return allotted_berth_id;
    }

    public void setAllotted_berth_id(Long allotted_berth_id) {
        this.allotted_berth_id = allotted_berth_id;
    }

    public String getAllotted_status() {
        return allotted_status;
    }

    public void setAllotted_status(String allotted_status) {
        this.allotted_status = allotted_status;
    }
}

