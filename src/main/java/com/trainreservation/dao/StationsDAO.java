package com.trainreservation.dao;

import com.trainreservation.model.Station;
import com.trainreservation.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StationsDAO {

    public long create(Station station) throws SQLException {
        String sql = "INSERT INTO stations (station_name, station_code, city) VALUES (?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, station.getStation_name());
            ps.setString(2, station.getStation_code());
            ps.setString(3, station.getCity());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        return -1;
    }

    public Station findById(long stationId) throws SQLException {
        String sql = "SELECT * FROM stations WHERE station_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, stationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public Station findByCode(String stationCode) throws SQLException {
        String sql = "SELECT * FROM stations WHERE station_code=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, stationCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public boolean update(Station station) throws SQLException {
        String sql = "UPDATE stations SET station_name=?, station_code=?, city=? WHERE station_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, station.getStation_name());
            ps.setString(2, station.getStation_code());
            ps.setString(3, station.getCity());
            ps.setLong(4, station.getStation_id());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long stationId) throws SQLException {
        String sql = "DELETE FROM stations WHERE station_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, stationId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Station> findAll() throws SQLException {
        String sql = "SELECT * FROM stations ORDER BY station_name";
        List<Station> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) results.add(map(rs));
        }
        return results;
    }

    private Station map(ResultSet rs) throws SQLException {
        Station s = new Station();
        s.setStation_id(rs.getLong("station_id"));
        s.setStation_name(rs.getString("station_name"));
        s.setStation_code(rs.getString("station_code"));
        s.setCity(rs.getString("city"));
        return s;
    }
}

