package com.trainreservation.service;

import com.trainreservation.dao.BerthsDAO;
import com.trainreservation.dao.CoachesDAO;
import com.trainreservation.model.Berth;
import com.trainreservation.model.Coach;
import com.trainreservation.model.Passenger;
import com.trainreservation.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AllocationEngine {

    private final CoachesDAO coachesDAO = new CoachesDAO();
    private final BerthsDAO berthsDAO = new BerthsDAO();

    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final String STATUS_RAC = "RAC";
    private static final String STATUS_WAITLIST = "WAITLIST";

    public void allocateForBooking(long trainId,
                                    LocalDate journeyDate,
                                    String classType,
                                    String pnr,
                                    List<Passenger> passengers) throws SQLException {

        if (passengers == null || passengers.isEmpty()) return;

        List<Long> coachIds = getCoachIds(trainId, classType);
        if (coachIds.isEmpty()) {
            for (Passenger p : passengers) {
                p.setAllotted_status(STATUS_WAITLIST);
                p.setAllotted_berth_id(null);
            }
            return;
        }

        Map<Long, List<Berth>> berthsByCoachId = new HashMap<>();
        for (Long coachId : coachIds) {
            berthsByCoachId.put(coachId, berthsDAO.findByCoachId(coachId));
        }

        Set<Long> confirmedOccupiedBerths = new HashSet<>();
        Map<Long, Integer> racCountByBerthId = new HashMap<>();
        Set<Long> confirmedFemaleCoachIds = new HashSet<>();
        loadCurrentOccupancy(trainId, journeyDate, classType, confirmedOccupiedBerths, racCountByBerthId, confirmedFemaleCoachIds);

        // Rule 3: try to allocate all passengers in the same coach (then adjacent if required).
        int targetCoachIndex = 0;

        // Keep deterministic ordering for berth selection.
        for (int i = 0; i < passengers.size(); i++) {
            Passenger passenger = passengers.get(i);
            boolean isFemale = passenger.getGender() != null && passenger.getGender().equalsIgnoreCase("Female");

            boolean isSeniorOrDisabled = isSeniorOrDisabled(passenger);

            List<Long> candidateCoachIds = buildCandidateCoachOrder(
                    coachIds,
                    targetCoachIndex,
                    isFemale ? confirmedFemaleCoachIds : Set.of(),
                    isSeniorOrDisabled ? null : null,
                    isSeniorOrDisabled,
                    berthsByCoachId,
                    confirmedOccupiedBerths,
                    racCountByBerthId,
                    classType,
                    passenger
            );

            AllocationDecision decision = attemptAllocateInCoaches(
                    candidateCoachIds,
                    berthsByCoachId,
                    confirmedOccupiedBerths,
                    racCountByBerthId,
                    classType,
                    passenger
            );

            if (decision.status == STATUS_WAITLIST) {
                passenger.setAllotted_status(STATUS_WAITLIST);
                passenger.setAllotted_berth_id(null);
                continue;
            }

            passenger.setAllotted_status(decision.status);
            passenger.setAllotted_berth_id(decision.berthId);

            if (STATUS_CONFIRMED.equals(decision.status)) {
                confirmedOccupiedBerths.add(decision.berthId);
            } else if (STATUS_RAC.equals(decision.status)) {
                racCountByBerthId.put(decision.berthId, racCountByBerthId.getOrDefault(decision.berthId, 0) + 1);
            }

            // Update Rule 3 target coach index when we manage to allocate.
            int allocatedCoachIndex = coachIds.indexOf(decision.coachId);
            if (allocatedCoachIndex >= 0) {
                // If possible, keep the original coach. Otherwise, move to the closest feasible coach.
                targetCoachIndex = allocatedCoachIndex;
            }
        }
    }

    private boolean isSeniorOrDisabled(Passenger passenger) {
        if (passenger == null) return false;
        if (passenger.isIs_disabled()) return true;

        String gender = passenger.getGender() == null ? "" : passenger.getGender();
        boolean isMale = gender.equalsIgnoreCase("Male");
        int age = passenger.getAge();

        if (isMale) return age >= 60;
        // For non-male (typically Female), use the female threshold
        return age >= 58;
    }

    private List<Long> getCoachIds(long trainId, String classType) throws SQLException {
        String sql = "SELECT coach_id FROM coaches WHERE train_id=? AND coach_type=? ORDER BY coach_id";
        List<Long> coachIds = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, trainId);
            ps.setString(2, classType);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) coachIds.add(rs.getLong("coach_id"));
            }
        }
        return coachIds;
    }

    private void loadCurrentOccupancy(long trainId,
                                        LocalDate journeyDate,
                                        String classType,
                                        Set<Long> confirmedOccupiedBerths,
                                        Map<Long, Integer> racCountByBerthId,
                                        Set<Long> confirmedFemaleCoachIds) throws SQLException {
        String sql =
                "SELECT p.allotted_berth_id, p.allotted_status, p.gender, c.coach_id " +
                "FROM passengers p " +
                "JOIN bookings b ON b.pnr = p.pnr " +
                "JOIN berths br ON br.berth_id = p.allotted_berth_id " +
                "JOIN coaches c ON c.coach_id = br.coach_id " +
                "WHERE b.train_id=? AND b.journey_date=? AND b.class_type=? " +
                "AND p.allotted_berth_id IS NOT NULL AND b.booking_status <> 'CANCELLED' " +
                "AND p.allotted_status IN ('CONFIRMED','RAC')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, trainId);
            ps.setDate(2, java.sql.Date.valueOf(journeyDate));
            ps.setString(3, classType);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long berthId = rs.getLong("allotted_berth_id");
                    String status = rs.getString("allotted_status");
                    String gender = rs.getString("gender");
                    long coachId = rs.getLong("coach_id");

                    if (STATUS_CONFIRMED.equals(status)) {
                        confirmedOccupiedBerths.add(berthId);
                        if (gender != null && gender.equalsIgnoreCase("Female")) {
                            confirmedFemaleCoachIds.add(coachId);
                        }
                    } else if (STATUS_RAC.equals(status)) {
                        racCountByBerthId.put(berthId, racCountByBerthId.getOrDefault(berthId, 0) + 1);
                    }
                }
            }
        }
    }

    private List<Long> buildCandidateCoachOrder(List<Long> coachIds,
                                                 int targetCoachIndex,
                                                 Set<Long> desiredCoachIds,
                                                 Set<Long> ignored,
                                                 boolean seniorOrDisabled,
                                                 Map<Long, List<Berth>> berthsByCoachId,
                                                 Set<Long> confirmedOccupiedBerths,
                                                 Map<Long, Integer> racCountByBerthId,
                                                 String classType,
                                                 Passenger passenger) {

        List<Long> ordered = new ArrayList<>(coachIds);
        Set<Long> seniorDesiredCoaches = null;

        if (seniorOrDisabled) {
            // Rule 1: search available LOWER berth in any coach first.
            seniorDesiredCoaches = new HashSet<>();
            for (Long coachId : coachIds) {
                if (hasAvailableRegularBerthOfType(coachId, berthsByCoachId, confirmedOccupiedBerths, racCountByBerthId, "Lower")) {
                    seniorDesiredCoaches.add(coachId);
                }
            }
            if (seniorDesiredCoaches.isEmpty()) {
                // If Lower not available, "next best" applies within regular berths.
                for (Long coachId : coachIds) {
                    if (hasAnyAvailableRegularBerth(coachId, berthsByCoachId, confirmedOccupiedBerths, racCountByBerthId, classType)) {
                        seniorDesiredCoaches.add(coachId);
                    }
                }
            }
            if (seniorDesiredCoaches.isEmpty()) {
                seniorDesiredCoaches = new HashSet<>(coachIds);
            }
        }

        final Set<Long> finalDesired = seniorOrDisabled ? seniorDesiredCoaches : desiredCoachIds;

        ordered.sort(Comparator.comparingInt(coachId -> {
            int desiredFlag = finalDesired != null && finalDesired.contains(coachId) ? 0 : 1;
            int idx = coachIds.indexOf(coachId);
            int dist = Math.abs(idx - targetCoachIndex);
            return desiredFlag * 1000 + dist;
        }));
        return ordered;
    }

    private boolean hasAnyAvailableRegularBerth(long coachId,
                                                 Map<Long, List<Berth>> berthsByCoachId,
                                                 Set<Long> confirmedOccupiedBerths,
                                                 Map<Long, Integer> racCountByBerthId,
                                                 String classType) {
        List<Berth> berths = berthsByCoachId.getOrDefault(coachId, List.of());
        for (Berth b : berths) {
            if (isRegularTypeForClass(b.getBerth_type(), classType) && !confirmedOccupiedBerths.contains(b.getBerth_id())) {
                return true;
            }
        }
        return false;
    }

    private boolean hasAvailableRegularBerthOfType(long coachId,
                                                    Map<Long, List<Berth>> berthsByCoachId,
                                                    Set<Long> confirmedOccupiedBerths,
                                                    Map<Long, Integer> racCountByBerthId,
                                                    String berthType) {
        List<Berth> berths = berthsByCoachId.getOrDefault(coachId, List.of());
        for (Berth b : berths) {
            if (berthType.equalsIgnoreCase(b.getBerth_type()) && !confirmedOccupiedBerths.contains(b.getBerth_id())) {
                return true;
            }
        }
        return false;
    }

    private AllocationDecision attemptAllocateInCoaches(List<Long> candidateCoachIds,
                                                       Map<Long, List<Berth>> berthsByCoachId,
                                                       Set<Long> confirmedOccupiedBerths,
                                                       Map<Long, Integer> racCountByBerthId,
                                                       String classType,
                                                       Passenger passenger) {

        boolean seniorOrDisabled = isSeniorOrDisabled(passenger);
        boolean femalePassenger = passenger.getGender() != null && passenger.getGender().equalsIgnoreCase("Female");

        List<String> berthPreferenceOrder = getRegularBerthPreferenceOrder(passenger, seniorOrDisabled, classType);

        for (Long coachId : candidateCoachIds) {
            Long regularBerthId = findFirstAvailableRegularBerth(coachId, berthPreferenceOrder, berthsByCoachId, confirmedOccupiedBerths, classType);
            if (regularBerthId != null) {
                return new AllocationDecision(STATUS_CONFIRMED, regularBerthId, coachId);
            }

            Long racBerthId = findFirstAvailableRacBerth(coachId, berthsByCoachId, confirmedOccupiedBerths, racCountByBerthId);
            if (racBerthId != null) {
                return new AllocationDecision(STATUS_RAC, racBerthId, coachId);
            }
        }

        return new AllocationDecision(STATUS_WAITLIST, null, -1);
    }

    private List<String> getRegularBerthPreferenceOrder(Passenger passenger,
                                                        boolean seniorOrDisabled,
                                                        String classType) {
        if (seniorOrDisabled) {
            return getSeniorPreferenceOrder(classType);
        }

        String pref = passenger.getBerth_preference();
        if (pref != null && !pref.equalsIgnoreCase("NoPreference")) {
            List<String> order = new ArrayList<>();
            order.add(pref);
            order.addAll(getDefaultRegularOrder(classType, true));
            return dedupe(order);
        }

        return getDefaultRegularOrder(classType, true);
    }

    private List<String> getSeniorPreferenceOrder(String classType) {
        // Rule 1: Prefer LOWER first; then next best regular.
        if ("2AC".equalsIgnoreCase(classType)) {
            List<String> order = new ArrayList<>();
            order.add("Lower");
            order.add("Upper");
            order.add("SideUpper");
            return order;
        }
        if ("1AC".equalsIgnoreCase(classType)) {
            List<String> order = new ArrayList<>();
            order.add("Lower");
            order.add("Upper");
            return order;
        }
        // SL / 3AC
        List<String> order = new ArrayList<>();
        order.add("Lower");
        order.add("Middle");
        order.add("Upper");
        order.add("SideUpper");
        return order;
    }

    private List<String> getDefaultRegularOrder(String classType, boolean includeSideUpper) {
        if ("2AC".equalsIgnoreCase(classType)) {
            List<String> order = new ArrayList<>();
            order.add("Lower");
            order.add("Upper");
            if (includeSideUpper) order.add("SideUpper");
            return order;
        }
        if ("1AC".equalsIgnoreCase(classType)) {
            List<String> order = new ArrayList<>();
            order.add("Lower");
            order.add("Upper");
            return order;
        }
        List<String> order = new ArrayList<>();
        order.add("Lower");
        order.add("Middle");
        order.add("Upper");
        if (includeSideUpper) order.add("SideUpper");
        return order;
    }

    private boolean isRegularTypeForClass(String berthType, String classType) {
        if (berthType == null) return false;
        if (berthType.equalsIgnoreCase("SideLower")) return false; // RAC pool

        if ("1AC".equalsIgnoreCase(classType)) {
            return berthType.equalsIgnoreCase("Lower") || berthType.equalsIgnoreCase("Upper");
        }
        if ("2AC".equalsIgnoreCase(classType)) {
            return berthType.equalsIgnoreCase("Lower") || berthType.equalsIgnoreCase("Upper") || berthType.equalsIgnoreCase("SideUpper");
        }
        // SL / 3AC
        return berthType.equalsIgnoreCase("Lower") || berthType.equalsIgnoreCase("Middle") ||
                berthType.equalsIgnoreCase("Upper") || berthType.equalsIgnoreCase("SideUpper");
    }

    private Long findFirstAvailableRegularBerth(long coachId,
                                                List<String> berthPreferenceOrder,
                                                Map<Long, List<Berth>> berthsByCoachId,
                                                Set<Long> confirmedOccupiedBerths,
                                                String classType) {
        List<Berth> berths = berthsByCoachId.getOrDefault(coachId, List.of());

        for (String preferredType : berthPreferenceOrder) {
            for (Berth b : berths) {
                if (preferredType != null && preferredType.equalsIgnoreCase(b.getBerth_type())) {
                    if (isRegularTypeForClass(b.getBerth_type(), classType) && !confirmedOccupiedBerths.contains(b.getBerth_id())) {
                        return b.getBerth_id();
                    }
                }
            }
        }

        // If preference order didn't match (e.g., preferred is SideLower), fall back to any regular berth by IR order.
        List<String> fallback = getDefaultRegularOrder(classType, true);
        for (String t : fallback) {
            for (Berth b : berths) {
                if (t.equalsIgnoreCase(b.getBerth_type()) && isRegularTypeForClass(b.getBerth_type(), classType) && !confirmedOccupiedBerths.contains(b.getBerth_id())) {
                    return b.getBerth_id();
                }
            }
        }
        return null;
    }

    private Long findFirstAvailableRacBerth(long coachId,
                                              Map<Long, List<Berth>> berthsByCoachId,
                                              Set<Long> confirmedOccupiedBerths,
                                              Map<Long, Integer> racCountByBerthId) {
        List<Berth> berths = berthsByCoachId.getOrDefault(coachId, List.of());
        for (Berth b : berths) {
            if (b.getBerth_type() != null && b.getBerth_type().equalsIgnoreCase("SideLower") && !confirmedOccupiedBerths.contains(b.getBerth_id())) {
                int count = racCountByBerthId.getOrDefault(b.getBerth_id(), 0);
                if (count < 2) return b.getBerth_id();
            }
        }
        return null;
    }

    private List<String> dedupe(List<String> input) {
        List<String> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String s : input) {
            if (s == null) continue;
            String key = s.toLowerCase();
            if (seen.add(key)) out.add(s);
        }
        return out;
    }

    private static class AllocationDecision {
        private final String status;
        private final Long berthId;
        private final long coachId;

        private AllocationDecision(String status, Long berthId, long coachId) {
            this.status = status;
            this.berthId = berthId;
            this.coachId = coachId;
        }
    }
}

