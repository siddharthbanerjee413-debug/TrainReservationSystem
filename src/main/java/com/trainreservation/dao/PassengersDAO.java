package com.trainreservation.dao;

import com.trainreservation.model.Passenger;
import com.trainreservation.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PassengersDAO {

    public long create(Passenger passenger) throws SQLException {
        String sql = "INSERT INTO passengers (pnr, name, age, gender, berth_preference, is_senior_citizen, is_disabled, allotted_berth_id, allotted_status) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, passenger.getPnr());
            ps.setString(2, passenger.getName());
            ps.setInt(3, passenger.getAge());
            ps.setString(4, passenger.getGender());
            ps.setString(5, passenger.getBerth_preference());
            ps.setBoolean(6, passenger.isIs_senior_citizen());
            ps.setBoolean(7, passenger.isIs_disabled());

            if (passenger.getAllotted_berth_id() != null) {
                ps.setLong(8, passenger.getAllotted_berth_id());
            } else {
                ps.setNull(8, java.sql.Types.BIGINT);
            }
            ps.setString(9, passenger.getAllotted_status());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        return -1;
    }

    public Passenger findById(long passengerId) throws SQLException {
        String sql = "SELECT * FROM passengers WHERE passenger_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, passengerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public List<Passenger> findByPnr(String pnr) throws SQLException {
        String sql = "SELECT * FROM passengers WHERE pnr=? ORDER BY passenger_id";
        List<Passenger> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(map(rs));
            }
        }
        return results;
    }

    public boolean update(Passenger passenger) throws SQLException {
        String sql = "UPDATE passengers SET pnr=?, name=?, age=?, gender=?, berth_preference=?, is_senior_citizen=?, is_disabled=?, allotted_berth_id=?, allotted_status=? WHERE passenger_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, passenger.getPnr());
            ps.setString(2, passenger.getName());
            ps.setInt(3, passenger.getAge());
            ps.setString(4, passenger.getGender());
            ps.setString(5, passenger.getBerth_preference());
            ps.setBoolean(6, passenger.isIs_senior_citizen());
            ps.setBoolean(7, passenger.isIs_disabled());

            if (passenger.getAllotted_berth_id() != null) {
                ps.setLong(8, passenger.getAllotted_berth_id());
            } else {
                ps.setNull(8, java.sql.Types.BIGINT);
            }

            ps.setString(9, passenger.getAllotted_status());
            ps.setLong(10, passenger.getPassenger_id());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long passengerId) throws SQLException {
        String sql = "DELETE FROM passengers WHERE passenger_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, passengerId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateAllotted(long passengerId, Long berthId, String allottedStatus) throws SQLException {
        String sql = "UPDATE passengers SET allotted_berth_id=?, allotted_status=? WHERE passenger_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (berthId != null) {
                ps.setLong(1, berthId);
            } else {
                ps.setNull(1, java.sql.Types.BIGINT);
            }
            ps.setString(2, allottedStatus);
            ps.setLong(3, passengerId);
            return ps.executeUpdate() > 0;
        }
    }

    private Passenger map(ResultSet rs) throws SQLException {
        Passenger p = new Passenger();
        p.setPassenger_id(rs.getLong("passenger_id"));
        p.setPnr(rs.getString("pnr"));
        p.setName(rs.getString("name"));
        p.setAge(rs.getInt("age"));
        p.setGender(rs.getString("gender"));
        p.setBerth_preference(rs.getString("berth_preference"));
        p.setIs_senior_citizen(rs.getBoolean("is_senior_citizen"));
        p.setIs_disabled(rs.getBoolean("is_disabled"));
        long berthId = rs.getLong("allotted_berth_id");
        if (rs.wasNull()) {
            p.setAllotted_berth_id(null);
        } else {
            p.setAllotted_berth_id(berthId);
        }
        p.setAllotted_status(rs.getString("allotted_status"));
        return p;
    }
}

