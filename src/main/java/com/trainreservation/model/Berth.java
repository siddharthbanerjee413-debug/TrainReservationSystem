package com.trainreservation.model;

public class Berth {
    private Long berth_id;
    private Long coach_id;
    private int berth_number;
    private String berth_type;
    private boolean is_rac;

    public Berth() {
    }

    public Long getBerth_id() {
        return berth_id;
    }

    public void setBerth_id(Long berth_id) {
        this.berth_id = berth_id;
    }

    public Long getCoach_id() {
        return coach_id;
    }

    public void setCoach_id(Long coach_id) {
        this.coach_id = coach_id;
    }

    public int getBerth_number() {
        return berth_number;
    }

    public void setBerth_number(int berth_number) {
        this.berth_number = berth_number;
    }

    public String getBerth_type() {
        return berth_type;
    }

    public void setBerth_type(String berth_type) {
        this.berth_type = berth_type;
    }

    public boolean isIs_rac() {
        return is_rac;
    }

    public void setIs_rac(boolean is_rac) {
        this.is_rac = is_rac;
    }
}

