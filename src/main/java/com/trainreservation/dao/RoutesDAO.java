package com.trainreservation.dao;

import com.trainreservation.model.Route;
import com.trainreservation.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class RoutesDAO {

    public long create(Route route) throws SQLException {
        String sql = "INSERT INTO routes (train_id, station_id, stop_number, arrival_time, departure_time, distance_from_source) VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, route.getTrain_id());
            ps.setLong(2, route.getStation_id());
            ps.setInt(3, route.getStop_number());

            Time arr = route.getArrival_time();
            if (arr != null) ps.setTime(4, arr); else ps.setNull(4, java.sql.Types.TIME);

            Time dep = route.getDeparture_time();
            if (dep != null) ps.setTime(5, dep); else ps.setNull(5, java.sql.Types.TIME);

            ps.setInt(6, route.getDistance_from_source());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        return -1;
    }

    public Route findById(long routeId) throws SQLException {
        String sql = "SELECT * FROM routes WHERE route_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, routeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public List<Route> findByTrainId(long trainId) throws SQLException {
        String sql = "SELECT * FROM routes WHERE train_id=? ORDER BY stop_number";
        List<Route> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, trainId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(map(rs));
            }
        }
        return results;
    }

    public boolean update(Route route) throws SQLException {
        String sql = "UPDATE routes SET train_id=?, station_id=?, stop_number=?, arrival_time=?, departure_time=?, distance_from_source=? WHERE route_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, route.getTrain_id());
            ps.setLong(2, route.getStation_id());
            ps.setInt(3, route.getStop_number());

            Time arr = route.getArrival_time();
            if (arr != null) ps.setTime(4, arr); else ps.setNull(4, java.sql.Types.TIME);

            Time dep = route.getDeparture_time();
            if (dep != null) ps.setTime(5, dep); else ps.setNull(5, java.sql.Types.TIME);

            ps.setInt(6, route.getDistance_from_source());
            ps.setLong(7, route.getRoute_id());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long routeId) throws SQLException {
        String sql = "DELETE FROM routes WHERE route_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, routeId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteByTrainIdAndStopNumber(long trainId, int stopNumber) throws SQLException {
        String sql = "DELETE FROM routes WHERE train_id=? AND stop_number=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, trainId);
            ps.setInt(2, stopNumber);
            return ps.executeUpdate() > 0;
        }
    }

    private Route map(ResultSet rs) throws SQLException {
        Route r = new Route();
        r.setRoute_id(rs.getLong("route_id"));
        r.setTrain_id(rs.getLong("train_id"));
        r.setStation_id(rs.getLong("station_id"));
        r.setStop_number(rs.getInt("stop_number"));
        r.setArrival_time(rs.getTime("arrival_time"));
        r.setDeparture_time(rs.getTime("departure_time"));
        r.setDistance_from_source(rs.getInt("distance_from_source"));
        return r;
    }
}

