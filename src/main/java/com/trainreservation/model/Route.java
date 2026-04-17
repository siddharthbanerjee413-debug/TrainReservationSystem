package com.trainreservation.model;

import java.sql.Time;

public class Route {
    private Long route_id;
    private Long train_id;
    private Long station_id;
    private int stop_number;
    private Time arrival_time;
    private Time departure_time;
    private int distance_from_source;

    public Route() {
    }

    public Long getRoute_id() {
        return route_id;
    }

    public void setRoute_id(Long route_id) {
        this.route_id = route_id;
    }

    public Long getTrain_id() {
        return train_id;
    }

    public void setTrain_id(Long train_id) {
        this.train_id = train_id;
    }

    public Long getStation_id() {
        return station_id;
    }

    public void setStation_id(Long station_id) {
        this.station_id = station_id;
    }

    public int getStop_number() {
        return stop_number;
    }

    public void setStop_number(int stop_number) {
        this.stop_number = stop_number;
    }

    public Time getArrival_time() {
        return arrival_time;
    }

    public void setArrival_time(Time arrival_time) {
        this.arrival_time = arrival_time;
    }

    public Time getDeparture_time() {
        return departure_time;
    }

    public void setDeparture_time(Time departure_time) {
        this.departure_time = departure_time;
    }

    public int getDistance_from_source() {
        return distance_from_source;
    }

    public void setDistance_from_source(int distance_from_source) {
        this.distance_from_source = distance_from_source;
    }
}

