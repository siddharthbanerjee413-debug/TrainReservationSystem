package com.trainreservation.service;

import com.trainreservation.dao.BookingsDAO;

import java.security.SecureRandom;
import java.sql.SQLException;

public class PNRGenerator {

    private final SecureRandom random = new SecureRandom();
    private final BookingsDAO bookingsDAO = new BookingsDAO();

    public String generateUniquePnr() throws SQLException {
        for (int attempt = 0; attempt < 50; attempt++) {
            String pnr = generateCandidatePnr();
            if (bookingsDAO.findByPnr(pnr) == null) {
                return pnr;
            }
        }
        // Fallback: extremely unlikely in practice, but ensures we return something.
        return generateCandidatePnr();
    }

    private String generateCandidatePnr() {
        // 10-digit numeric PNR; first digit non-zero.
        int first = 1 + random.nextInt(9);
        StringBuilder sb = new StringBuilder();
        sb.append(first);
        for (int i = 0; i < 9; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}

