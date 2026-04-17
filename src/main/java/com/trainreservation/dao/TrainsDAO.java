package com.trainreservation.dao;

import com.trainreservation.model.Train;
import com.trainreservation.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TrainsDAO {

    public long create(Train train) throws SQLException {
        String sql = "INSERT INTO trains (train_number, train_name, train_type, days_running, is_active) VALUES (?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, train.getTrain_number());
            ps.setString(2, train.getTrain_name());
            ps.setString(3, train.getTrain_type());
            ps.setString(4, train.getDays_running());
            ps.setBoolean(5, train.isIs_active());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        return -1;
    }

    public Train findById(long trainId) throws SQLException {
        String sql = "SELECT * FROM trains WHERE train_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, trainId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public Train findByTrainNumber(String trainNumber) throws SQLException {
        String sql = "SELECT * FROM trains WHERE train_number=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, trainNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public boolean update(Train train) throws SQLException {
        String sql = "UPDATE trains SET train_number=?, train_name=?, train_type=?, days_running=?, is_active=? WHERE train_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, train.getTrain_number());
            ps.setString(2, train.getTrain_name());
            ps.setString(3, train.getTrain_type());
            ps.setString(4, train.getDays_running());
            ps.setBoolean(5, train.isIs_active());
            ps.setLong(6, train.getTrain_id());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long trainId) throws SQLException {
        String sql = "DELETE FROM trains WHERE train_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, trainId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Train> findAll() throws SQLException {
        String sql = "SELECT * FROM trains ORDER BY train_number";
        List<Train> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) results.add(map(rs));
        }
        return results;
    }

    private Train map(ResultSet rs) throws SQLException {
        Train t = new Train();
        t.setTrain_id(rs.getLong("train_id"));
        t.setTrain_number(rs.getString("train_number"));
        t.setTrain_name(rs.getString("train_name"));
        t.setTrain_type(rs.getString("train_type"));
        t.setDays_running(rs.getString("days_running"));
        t.setIs_active(rs.getBoolean("is_active"));
        return t;
    }
}

