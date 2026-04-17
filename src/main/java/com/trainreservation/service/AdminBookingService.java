package com.trainreservation.service;

import com.trainreservation.dao.BookingsDAO;
import com.trainreservation.dao.CancellationsDAO;
import com.trainreservation.dao.PassengersDAO;
import com.trainreservation.model.Cancellation;
import com.trainreservation.model.Passenger;
import com.trainreservation.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class AdminBookingService {

    private final BookingsDAO bookingsDAO = new BookingsDAO();
    private final PassengersDAO passengersDAO = new PassengersDAO();
    private final CancellationsDAO cancellationsDAO = new CancellationsDAO();
    private final RefundCalculator refundCalculator = new RefundCalculator();
    private final AllocationEngine allocationEngine = new AllocationEngine();

    public DashboardStats getDashboardStats(LocalDate date) throws SQLException {
        String sqlCountTrains = "SELECT COUNT(*) AS cnt FROM trains";
        String sqlCountBookings = "SELECT COUNT(*) AS cnt FROM bookings WHERE journey_date=? AND booking_status <> 'CANCELLED'";
        String sqlRevenueBookings = "SELECT COALESCE(SUM(total_fare),0) AS rev FROM bookings WHERE journey_date=? AND booking_status <> 'CANCELLED'";
        String sqlWaitlists = "SELECT COUNT(*) AS cnt FROM bookings WHERE journey_date=? AND booking_status='WAITLIST'";

        long totalTrains = queryLong(sqlCountTrains, null);
        long totalBookings = queryLong(sqlCountBookings, new Object[]{java.sql.Date.valueOf(date)});
        BigDecimal revenue = queryBigDecimal(sqlRevenueBookings, new Object[]{java.sql.Date.valueOf(date)});
        long activeWaitlists = queryLong(sqlWaitlists, new Object[]{java.sql.Date.valueOf(date)});

        return new DashboardStats(totalTrains, totalBookings, revenue, activeWaitlists);
    }

    private long queryLong(String sql, Object[] params) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (params != null) {
                for (int i = 0; i < params.length; i++) {
                    ps.setObject(i + 1, params[i]);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong("cnt");
            }
        }
        return 0;
    }

    private BigDecimal queryBigDecimal(String sql, Object[] params) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (params != null) {
                for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    public List<TopRoute> getTopRoutes(LocalDate fromDate, LocalDate toDate, int limit) throws SQLException {
        // "Route" label = first station_code - last station_code for each train (based on routes.stop_number).
        String sql =
                "SELECT CONCAT(fs.station_code,' - ',ls.station_code) AS route_label, COUNT(*) AS cnt " +
                "FROM bookings b " +
                "JOIN trains t ON t.train_id=b.train_id " +
                "JOIN routes fs ON fs.train_id=t.train_id " +
                "JOIN routes ls ON ls.train_id=t.train_id " +
                "JOIN stations sfs ON sfs.station_id=fs.station_id " +
                "JOIN stations sls ON sls.station_id=ls.station_id " +
                "WHERE b.journey_date BETWEEN ? AND ? " +
                "  AND b.booking_status <> 'CANCELLED' " +
                "  AND fs.stop_number=(SELECT MIN(r2.stop_number) FROM routes r2 WHERE r2.train_id=t.train_id) " +
                "  AND ls.stop_number=(SELECT MAX(r3.stop_number) FROM routes r3 WHERE r3.train_id=t.train_id) " +
                "GROUP BY route_label " +
                "ORDER BY cnt DESC " +
                "LIMIT " + limit;

        List<TopRoute> out = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(fromDate));
            ps.setDate(2, java.sql.Date.valueOf(toDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new TopRoute(rs.getString("route_label"), rs.getLong("cnt")));
                }
            }
        }
        return out;
    }

    public List<DailyBookings> getBookingsLast7Days(LocalDate endDate) throws SQLException {
        LocalDate startDate = endDate.minusDays(6);
        String sql =
                "SELECT journey_date, COUNT(*) AS cnt " +
                "FROM bookings " +
                "WHERE journey_date BETWEEN ? AND ? " +
                "  AND booking_status <> 'CANCELLED' " +
                "GROUP BY journey_date " +
                "ORDER BY journey_date ASC";

        long[] counts = new long[7];

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(startDate));
            ps.setDate(2, java.sql.Date.valueOf(endDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.sql.Date d = rs.getDate("journey_date");
                    long cnt = rs.getLong("cnt");
                    LocalDate dd = d.toLocalDate();
                    int idx = (int) (dd.toEpochDay() - startDate.toEpochDay());
                    if (idx >= 0 && idx < 7) counts[idx] = cnt;
                }
            }
        }

        List<DailyBookings> rows = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            rows.add(new DailyBookings(startDate.plusDays(i), counts[i]));
        }
        return rows;
    }

    public void processCancellationRequest(long cancelId) throws SQLException {
        Cancellation cancel = cancellationsDAO.findById(cancelId);
        if (cancel == null) return;
        if ("PROCESSED".equalsIgnoreCase(cancel.getRefund_status())) return;

        String pnr = cancel.getPnr();

        // Determine train_id/class_type/journey_date for this PNR
        TrainJourneyContext ctx = loadTrainJourneyContextForPnr(pnr);
        if (ctx == null) return;

        LocalDate journeyDate = ctx.journeyDate;
        String classType = ctx.classType;

        // Determine booking status BEFORE marking as cancelled
        String oldBookingStatus = loadBookingStatus(pnr);

        LocalDateTime cancelledAt = LocalDateTime.ofInstant(Instant.now(), ZoneId.systemDefault());
        LocalDateTime departureDateTime = loadDepartureDateTime(ctx.trainId, journeyDate);

        BigDecimal refundAmount = refundCalculator.calculateRefundAmount(cancel.getRefund_amount() != null ? cancel.getRefund_amount() : ctx.totalFare, cancelledAt, departureDateTime);

        // Update cancellation record
        Cancellation update = new Cancellation();
        update.setCancel_id(cancel.getCancel_id());
        update.setPnr(pnr);
        update.setCancelled_at(cancel.getCancelled_at());
        update.setRefund_amount(refundAmount);
        update.setRefund_status("PROCESSED");
        cancellationsDAO.update(update);

        // If old booking was CONFIRMED, follow auto-promotion rules.
        // 1) free seats for this PNR first
        List<Long> freedConfirmedBerthIds = loadConfirmedBerthsInPnrBeforeCancel(pnr);
        // Also free RAC berth assignments if any (so manifest/availability doesn't get stuck)
        freeAllBerthsInPnr(pnr);

        bookingsDAO.updateBookingStatus(pnr, "CANCELLED");

        if (!"CONFIRMED".equalsIgnoreCase(oldBookingStatus)) {
            return;
        }

        // Auto-promotion:
        // For each freed regular berth: first RAC -> CONFIRMED, then WAITLIST -> RAC (into the freed RAC side-lower berth)
        for (Long freedRegularBerthId : freedConfirmedBerthIds) {
            RacPassenger rac = findFirstRacPassenger(ctx.trainId, journeyDate, classType);
            if (rac == null) break;

            // Promote RAC passenger to CONFIRMED berth
            passengersDAO.updateAllotted(rac.passengerId, freedRegularBerthId, "CONFIRMED");
            bookingsDAO.updateBookingStatus(rac.pnr, "CONFIRMED");

            // Now promote WAITLIST to RAC in the old RAC berth
            WaitlistPassenger wl = findFirstWaitlistPassenger(ctx.trainId, journeyDate, classType);
            if (wl == null) break;

            passengersDAO.updateAllotted(wl.passengerId, rac.sideLowerBerthId, "RAC");
            bookingsDAO.updateBookingStatus(wl.pnr, "RAC");
        }
    }

    public boolean promoteFirstWaitlistToConfirmed(long trainId, LocalDate journeyDate, String classType) throws SQLException {
        // Find earliest WAITLIST passenger for this train/date/class.
        WaitlistPassenger wl = findFirstWaitlistPassengerForTrain(trainId, journeyDate, classType);
        if (wl == null) return false;

        Passenger passenger = loadPassengerById(wl.passengerId);
        if (passenger == null) return false;

        List<Passenger> list = new ArrayList<>();
        list.add(passenger);

        allocationEngine.allocateForBooking(trainId, journeyDate, classType, wl.pnr, list);

        if (list.get(0) == null) return false;

        String newStatus = list.get(0).getAllotted_status();
        Long berthId = list.get(0).getAllotted_berth_id();

        if (!"CONFIRMED".equalsIgnoreCase(newStatus)) {
            // Not possible to move to confirmed right now.
            // Still persist the allocation if RAC (optional). Spec says WL -> CNF, so return false.
            return false;
        }

        passengersDAO.updateAllotted(wl.passengerId, berthId, "CONFIRMED");
        bookingsDAO.updateBookingStatus(wl.pnr, "CONFIRMED");
        return true;
    }

    private Passenger loadPassengerById(long passengerId) throws SQLException {
        // PassengersDAO doesn't have find by id; easiest approach: query directly.
        String sql = "SELECT * FROM passengers WHERE passenger_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, passengerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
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
                    if (rs.wasNull()) p.setAllotted_berth_id(null); else p.setAllotted_berth_id(berthId);
                    p.setAllotted_status(rs.getString("allotted_status"));
                    return p;
                }
            }
        }
        return null;
    }

    private WaitlistPassenger findFirstWaitlistPassengerForTrain(long trainId, LocalDate journeyDate, String classType) throws SQLException {
        String sql =
                "SELECT p.passenger_id, p.pnr " +
                "FROM passengers p " +
                "JOIN bookings b ON b.pnr=p.pnr " +
                "WHERE b.train_id=? AND b.journey_date=? AND b.class_type=? " +
                "  AND b.booking_status='WAITLIST' AND p.allotted_status='WAITLIST' " +
                "ORDER BY b.booked_at ASC, p.passenger_id ASC " +
                "LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, trainId);
            ps.setDate(2, java.sql.Date.valueOf(journeyDate));
            ps.setString(3, classType);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    WaitlistPassenger wl = new WaitlistPassenger();
                    wl.passengerId = rs.getLong("passenger_id");
                    wl.pnr = rs.getString("pnr");
                    return wl;
                }
            }
        }
        return null;
    }

    private WaitlistPassenger findFirstWaitlistPassenger(long trainId, LocalDate journeyDate, String classType) throws SQLException {
        // Same as above, but kept separate for readability.
        return findFirstWaitlistPassengerForTrain(trainId, journeyDate, classType);
    }

    private RacPassenger findFirstRacPassenger(long trainId, LocalDate journeyDate, String classType) throws SQLException {
        String sql =
                "SELECT p.passenger_id, p.pnr, p.allotted_berth_id " +
                "FROM passengers p " +
                "JOIN bookings b ON b.pnr=p.pnr " +
                "JOIN berths br ON br.berth_id=p.allotted_berth_id " +
                "WHERE b.train_id=? AND b.journey_date=? AND b.class_type=? " +
                "  AND b.booking_status='RAC' AND p.allotted_status='RAC' " +
                "  AND br.berth_type='SideLower' " +
                "ORDER BY b.booked_at ASC, p.passenger_id ASC " +
                "LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, trainId);
            ps.setDate(2, java.sql.Date.valueOf(journeyDate));
            ps.setString(3, classType);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    RacPassenger rac = new RacPassenger();
                    rac.passengerId = rs.getLong("passenger_id");
                    rac.pnr = rs.getString("pnr");
                    rac.sideLowerBerthId = rs.getLong("allotted_berth_id");
                    return rac;
                }
            }
        }
        return null;
    }

    private List<Long> loadConfirmedBerthsInPnrBeforeCancel(String pnr) throws SQLException {
        String sql =
                "SELECT p.allotted_berth_id " +
                "FROM passengers p " +
                "JOIN bookings b ON b.pnr=p.pnr " +
                "WHERE p.pnr=? AND p.allotted_status='CONFIRMED' AND p.allotted_berth_id IS NOT NULL " +
                "ORDER BY p.passenger_id ASC";

        List<Long> berthIds = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) berthIds.add(rs.getLong(1));
            }
        }
        return berthIds;
    }

    private void freeAllBerthsInPnr(String pnr) throws SQLException {
        String sql = "UPDATE passengers SET allotted_berth_id=NULL, allotted_status='WAITLIST' WHERE pnr=? AND allotted_berth_id IS NOT NULL";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pnr);
            ps.executeUpdate();
        }
    }

    private String loadBookingStatus(String pnr) throws SQLException {
        String sql = "SELECT booking_status FROM bookings WHERE pnr=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("booking_status");
            }
        }
        return null;
    }

    private TrainJourneyContext loadTrainJourneyContextForPnr(String pnr) throws SQLException {
        String sql = "SELECT train_id, journey_date, class_type, total_fare FROM bookings WHERE pnr=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TrainJourneyContext ctx = new TrainJourneyContext();
                    ctx.trainId = rs.getLong("train_id");
                    ctx.journeyDate = rs.getDate("journey_date").toLocalDate();
                    ctx.classType = rs.getString("class_type");
                    ctx.totalFare = rs.getBigDecimal("total_fare");
                    return ctx;
                }
            }
        }
        return null;
    }

    private LocalDateTime loadDepartureDateTime(long trainId, LocalDate journeyDate) throws SQLException {
        // Use stop_number=1 departure_time as departure.
        String sql =
                "SELECT departure_time FROM routes " +
                "WHERE train_id=? AND stop_number=(SELECT MIN(stop_number) FROM routes WHERE train_id=?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, trainId);
            ps.setLong(2, trainId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    java.sql.Time t = rs.getTime("departure_time");
                    if (t != null) {
                        return LocalDateTime.of(journeyDate, t.toLocalTime());
                    }
                }
            }
        }

        // Fallback: use arrival_time at stop 1
        String sql2 =
                "SELECT arrival_time FROM routes " +
                "WHERE train_id=? AND stop_number=(SELECT MIN(stop_number) FROM routes WHERE train_id=?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql2)) {
            ps.setLong(1, trainId);
            ps.setLong(2, trainId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    java.sql.Time t = rs.getTime("arrival_time");
                    if (t != null) return LocalDateTime.of(journeyDate, t.toLocalTime());
                }
            }
        }

        // Final fallback: treat as now, so refund becomes 0.
        return LocalDateTime.of(journeyDate, LocalDateTime.now().toLocalTime());
    }

    @SuppressWarnings("unused")
    public static class DashboardStats {
        public final long totalTrains;
        public final long totalBookingsToday;
        public final BigDecimal totalRevenueToday;
        public final long activeWaitlists;

        public DashboardStats(long totalTrains, long totalBookingsToday, BigDecimal totalRevenueToday, long activeWaitlists) {
            this.totalTrains = totalTrains;
            this.totalBookingsToday = totalBookingsToday;
            this.totalRevenueToday = totalRevenueToday;
            this.activeWaitlists = activeWaitlists;
        }
    }

    @SuppressWarnings("unused")
    public static class TopRoute {
        public final String label;
        public final long count;

        public TopRoute(String label, long count) {
            this.label = label;
            this.count = count;
        }
    }

    @SuppressWarnings("unused")
    public static class DailyBookings {
        public final LocalDate date;
        public final long count;

        public DailyBookings(LocalDate date, long count) {
            this.date = date;
            this.count = count;
        }
    }

    private static class TrainJourneyContext {
        long trainId;
        LocalDate journeyDate;
        String classType;
        BigDecimal totalFare;
    }

    private static class RacPassenger {
        long passengerId;
        String pnr;
        long sideLowerBerthId;
    }

    private static class WaitlistPassenger {
        long passengerId;
        String pnr;
    }
}

