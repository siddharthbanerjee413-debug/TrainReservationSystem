package com.trainreservation.dao;

import com.trainreservation.model.User;
import com.trainreservation.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class UsersDAO {

    public long create(User user) throws SQLException {
        String sql = "INSERT INTO users (name,email,phone,password_hash,gender,dob,is_disabled,role,created_at) VALUES (?,?,?,?,?,?,?,?,NOW())";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getPassword_hash());
            ps.setString(5, user.getGender());

            LocalDate dob = user.getDob();
            if (dob != null) {
                ps.setDate(6, java.sql.Date.valueOf(dob));
            } else {
                ps.setDate(6, null);
            }

            ps.setBoolean(7, user.isIs_disabled());
            ps.setString(8, user.getRole());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        return -1;
    }

    public User findById(long userId) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public boolean update(User user) throws SQLException {
        String sql = "UPDATE users SET name=?, email=?, phone=?, password_hash=?, gender=?, dob=?, is_disabled=?, role=? WHERE user_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getPassword_hash());
            ps.setString(5, user.getGender());

            LocalDate dob = user.getDob();
            if (dob != null) {
                ps.setDate(6, java.sql.Date.valueOf(dob));
            } else {
                ps.setDate(6, null);
            }

            ps.setBoolean(7, user.isIs_disabled());
            ps.setString(8, user.getRole());
            ps.setLong(9, user.getUser_id());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePasswordHash(long userId, String passwordHash) throws SQLException {
        String sql = "UPDATE users SET password_hash=? WHERE user_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setLong(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long userId) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<User> findAll() throws SQLException {
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        List<User> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(map(rs));
            }
        }
        return results;
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUser_id(rs.getLong("user_id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setPassword_hash(rs.getString("password_hash"));
        u.setGender(rs.getString("gender"));

        java.sql.Date dob = rs.getDate("dob");
        if (dob != null) u.setDob(dob.toLocalDate());

        u.setIs_disabled(rs.getBoolean("is_disabled"));
        u.setRole(rs.getString("role"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        u.setCreated_at(createdAt);
        return u;
    }
}

