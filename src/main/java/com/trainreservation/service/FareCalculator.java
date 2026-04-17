package com.trainreservation.service;

import com.trainreservation.dao.FareConfigDAO;
import com.trainreservation.model.FareConfig;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;

public class FareCalculator {

    private final FareConfigDAO fareConfigDAO = new FareConfigDAO();

    public BigDecimal computeBaseFare(BigDecimal distanceKm, FareConfig config) {
        if (distanceKm == null || config == null) return BigDecimal.ZERO;
        return distanceKm
                .multiply(config.getBase_rate_per_km())
                .multiply(config.getClass_multiplier())
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal computeTotalFare(BigDecimal distanceKm, FareConfig config) {
        BigDecimal base = computeBaseFare(distanceKm, config);
        BigDecimal gst = base.multiply(new BigDecimal("0.05"));
        BigDecimal serviceCharge = new BigDecimal("30");
        return base.add(gst).add(serviceCharge).setScale(2, RoundingMode.HALF_UP);
    }

    public FareConfig getConfig(String trainType, String classType) throws SQLException {
        return fareConfigDAO.findByTrainTypeAndClassType(trainType, classType);
    }
}

