package com.trainreservation.dao;

import com.trainreservation.model.FareConfig;
import com.trainreservation.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FareConfigDAO {

    public long create(FareConfig config) throws SQLException {
        String sql = "INSERT INTO fare_config (train_type, class_type, base_rate_per_km, class_multiplier) VALUES (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, config.getTrain_type());
            ps.setString(2, config.getClass_type());
            ps.setBigDecimal(3, config.getBase_rate_per_km());
            ps.setBigDecimal(4, config.getClass_multiplier());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        return -1;
    }

    public FareConfig findById(long configId) throws SQLException {
        String sql = "SELECT * FROM fare_config WHERE config_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, configId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public FareConfig findByTrainTypeAndClassType(String trainType, String classType) throws SQLException {
        String sql = "SELECT * FROM fare_config WHERE train_type=? AND class_type=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, trainType);
            ps.setString(2, classType);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public boolean update(FareConfig config) throws SQLException {
        String sql = "UPDATE fare_config SET train_type=?, class_type=?, base_rate_per_km=?, class_multiplier=? WHERE config_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, config.getTrain_type());
            ps.setString(2, config.getClass_type());
            ps.setBigDecimal(3, config.getBase_rate_per_km());
            ps.setBigDecimal(4, config.getClass_multiplier());
            ps.setLong(5, config.getConfig_id());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long configId) throws SQLException {
        String sql = "DELETE FROM fare_config WHERE config_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, configId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<FareConfig> findAll() throws SQLException {
        String sql = "SELECT * FROM fare_config ORDER BY train_type, class_type";
        List<FareConfig> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) results.add(map(rs));
        }
        return results;
    }

    private FareConfig map(ResultSet rs) throws SQLException {
        FareConfig f = new FareConfig();
        f.setConfig_id(rs.getLong("config_id"));
        f.setTrain_type(rs.getString("train_type"));
        f.setClass_type(rs.getString("class_type"));
        f.setBase_rate_per_km(rs.getBigDecimal("base_rate_per_km"));
        f.setClass_multiplier(rs.getBigDecimal("class_multiplier"));
        return f;
    }
}

