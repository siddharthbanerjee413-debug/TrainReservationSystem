package com.trainreservation.dao;

import com.trainreservation.model.Berth;
import com.trainreservation.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BerthsDAO {

    public long create(Berth berth) throws SQLException {
        String sql = "INSERT INTO berths (coach_id, berth_number, berth_type, is_rac) VALUES (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, berth.getCoach_id());
            ps.setInt(2, berth.getBerth_number());
            ps.setString(3, berth.getBerth_type());
            ps.setBoolean(4, berth.isIs_rac());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        return -1;
    }

    public Berth findById(long berthId) throws SQLException {
        String sql = "SELECT * FROM berths WHERE berth_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, berthId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public List<Berth> findByCoachId(long coachId) throws SQLException {
        String sql = "SELECT * FROM berths WHERE coach_id=? ORDER BY berth_number";
        List<Berth> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, coachId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(map(rs));
            }
        }
        return results;
    }

    public boolean update(Berth berth) throws SQLException {
        String sql = "UPDATE berths SET coach_id=?, berth_number=?, berth_type=?, is_rac=? WHERE berth_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, berth.getCoach_id());
            ps.setInt(2, berth.getBerth_number());
            ps.setString(3, berth.getBerth_type());
            ps.setBoolean(4, berth.isIs_rac());
            ps.setLong(5, berth.getBerth_id());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long berthId) throws SQLException {
        String sql = "DELETE FROM berths WHERE berth_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, berthId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Berth> findByCoachAndType(long coachId, String berthType) throws SQLException {
        String sql = "SELECT * FROM berths WHERE coach_id=? AND berth_type=? ORDER BY berth_number";
        List<Berth> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, coachId);
            ps.setString(2, berthType);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(map(rs));
            }
        }
        return results;
    }

    private Berth map(ResultSet rs) throws SQLException {
        Berth b = new Berth();
        b.setBerth_id(rs.getLong("berth_id"));
        b.setCoach_id(rs.getLong("coach_id"));
        b.setBerth_number(rs.getInt("berth_number"));
        b.setBerth_type(rs.getString("berth_type"));
        b.setIs_rac(rs.getBoolean("is_rac"));
        return b;
    }
}

