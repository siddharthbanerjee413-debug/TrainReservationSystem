package com.trainreservation.dao;

import com.trainreservation.model.Cancellation;
import com.trainreservation.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class CancellationsDAO {

    public long create(Cancellation cancellation) throws SQLException {
        String sql = "INSERT INTO cancellations (pnr, cancelled_at, refund_amount, refund_status) VALUES (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cancellation.getPnr());
            Timestamp ts = cancellation.getCancelled_at();
            ps.setTimestamp(2, ts);
            ps.setBigDecimal(3, cancellation.getRefund_amount());
            ps.setString(4, cancellation.getRefund_status());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        return -1;
    }

    public Cancellation findById(long cancelId) throws SQLException {
        String sql = "SELECT * FROM cancellations WHERE cancel_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, cancelId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public List<Cancellation> findByPnr(String pnr) throws SQLException {
        String sql = "SELECT * FROM cancellations WHERE pnr=? ORDER BY cancelled_at DESC";
        List<Cancellation> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(map(rs));
            }
        }
        return results;
    }

    public boolean update(Cancellation cancellation) throws SQLException {
        String sql = "UPDATE cancellations SET pnr=?, cancelled_at=?, refund_amount=?, refund_status=? WHERE cancel_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cancellation.getPnr());
            ps.setTimestamp(2, cancellation.getCancelled_at());
            ps.setBigDecimal(3, cancellation.getRefund_amount());
            ps.setString(4, cancellation.getRefund_status());
            ps.setLong(5, cancellation.getCancel_id());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(long cancelId) throws SQLException {
        String sql = "DELETE FROM cancellations WHERE cancel_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, cancelId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Cancellation> findAll() throws SQLException {
        String sql = "SELECT * FROM cancellations ORDER BY cancelled_at DESC";
        List<Cancellation> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) results.add(map(rs));
        }
        return results;
    }

    private Cancellation map(ResultSet rs) throws SQLException {
        Cancellation c = new Cancellation();
        c.setCancel_id(rs.getLong("cancel_id"));
        c.setPnr(rs.getString("pnr"));
        c.setCancelled_at(rs.getTimestamp("cancelled_at"));
        c.setRefund_amount(rs.getBigDecimal("refund_amount"));
        c.setRefund_status(rs.getString("refund_status"));
        return c;
    }
}

