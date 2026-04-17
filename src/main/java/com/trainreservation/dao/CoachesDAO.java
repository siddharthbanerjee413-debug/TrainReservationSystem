package com.trainreservation.dao;

import com.trainreservation.model.Coach;
import com.trainreservation.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CoachesDAO {

    public long create(Coach coach) throws SQLException {
        String sql = "INSERT INTO coaches (train_id, coach_name, coach_type, total_seats) VALUES (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, coach.getTrain_id());
            ps.setString(2, coach.getCoach_name());
            ps.setString(3, coach.getCoach_type());
            ps.setInt(4, coach.getTotal_seats());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        return -1;
    }

    public Coach findById(long coachId) throws SQLException {
        String sql = "SELECT * FROM coaches WHERE coach_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, coachId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public List<Coach> findByTrainId(long trainId) throws SQLException {
        String sql = "SELECT * FROM coaches WHERE train_id=? ORDER BY coach_type, coach_name";
        List<Coach> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, trainId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(map(rs));
            }
        }
        return results;
    }

    public boolean update(Coach coach) throws SQLException {
        String sql = "UPDATE coaches SET train_id=?, coach_name=?, coach_type=?, total_seats=? WHERE coach_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, coach.getTrain_id());
            ps.setString(2, coach.getCoach_name());
            ps.setString(3, coach.getCoach_type());
            ps.setInt(4, coach.getTotal_seats());
            ps.setLong(5, coach.getCoach_id());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long coachId) throws SQLException {
        String sql = "DELETE FROM coaches WHERE coach_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, coachId);
            return ps.executeUpdate() > 0;
        }
    }

    private Coach map(ResultSet rs) throws SQLException {
        Coach c = new Coach();
        c.setCoach_id(rs.getLong("coach_id"));
        c.setTrain_id(rs.getLong("train_id"));
        c.setCoach_name(rs.getString("coach_name"));
        c.setCoach_type(rs.getString("coach_type"));
        c.setTotal_seats(rs.getInt("total_seats"));
        return c;
    }
}

