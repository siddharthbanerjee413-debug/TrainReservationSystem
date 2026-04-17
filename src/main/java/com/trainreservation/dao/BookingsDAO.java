package com.trainreservation.dao;

import com.trainreservation.model.Booking;
import com.trainreservation.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookingsDAO {

    public boolean create(Booking booking) throws SQLException {
        String sql = "INSERT INTO bookings (pnr, user_id, train_id, journey_date, class_type, total_fare, booking_status, booked_at) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, booking.getPnr());
            ps.setLong(2, booking.getUser_id());
            ps.setLong(3, booking.getTrain_id());

            LocalDate d = booking.getJourney_date();
            ps.setDate(4, d != null ? Date.valueOf(d) : null);

            ps.setString(5, booking.getClass_type());
            BigDecimal fare = booking.getTotal_fare();
            ps.setBigDecimal(6, fare != null ? fare : BigDecimal.ZERO);
            ps.setString(7, booking.getBooking_status());

            Timestamp ts = booking.getBooked_at();
            ps.setTimestamp(8, ts);
            return ps.executeUpdate() > 0;
        }
    }

    public Booking findByPnr(String pnr) throws SQLException {
        String sql = "SELECT * FROM bookings WHERE pnr=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public boolean update(Booking booking) throws SQLException {
        String sql = "UPDATE bookings SET user_id=?, train_id=?, journey_date=?, class_type=?, total_fare=?, booking_status=?, booked_at=? WHERE pnr=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, booking.getUser_id());
            ps.setLong(2, booking.getTrain_id());

            LocalDate d = booking.getJourney_date();
            ps.setDate(3, d != null ? Date.valueOf(d) : null);

            ps.setString(4, booking.getClass_type());
            ps.setBigDecimal(5, booking.getTotal_fare());
            ps.setString(6, booking.getBooking_status());
            ps.setTimestamp(7, booking.getBooked_at());
            ps.setString(8, booking.getPnr());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateBookingStatus(String pnr, String bookingStatus) throws SQLException {
        String sql = "UPDATE bookings SET booking_status=? WHERE pnr=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, bookingStatus);
            ps.setString(2, pnr);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String pnr) throws SQLException {
        String sql = "DELETE FROM bookings WHERE pnr=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pnr);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Booking> findAll() throws SQLException {
        String sql = "SELECT * FROM bookings ORDER BY booked_at DESC";
        List<Booking> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) results.add(map(rs));
        }
        return results;
    }

    public List<Booking> findByTrainIdAndJourneyDate(long trainId, LocalDate journeyDate) throws SQLException {
        String sql = "SELECT * FROM bookings WHERE train_id=? AND journey_date=? ORDER BY booked_at DESC";
        List<Booking> results = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, trainId);
            ps.setDate(2, journeyDate != null ? Date.valueOf(journeyDate) : null);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(map(rs));
            }
        }
        return results;
    }

    private Booking map(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setPnr(rs.getString("pnr"));
        b.setUser_id(rs.getLong("user_id"));
        b.setTrain_id(rs.getLong("train_id"));

        java.sql.Date d = rs.getDate("journey_date");
        if (d != null) b.setJourney_date(d.toLocalDate());

        b.setClass_type(rs.getString("class_type"));
        b.setTotal_fare(rs.getBigDecimal("total_fare"));
        b.setBooking_status(rs.getString("booking_status"));
        b.setBooked_at(rs.getTimestamp("booked_at"));
        return b;
    }
}

