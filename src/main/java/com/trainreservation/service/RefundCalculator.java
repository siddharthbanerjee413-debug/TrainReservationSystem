package com.trainreservation.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

public class RefundCalculator {

    public BigDecimal calculateRefundAmount(BigDecimal totalFare,
                                              LocalDateTime cancelledAt,
                                              LocalDateTime departureDateTime) {
        if (totalFare == null) return BigDecimal.ZERO;
        if (cancelledAt == null || departureDateTime == null) return BigDecimal.ZERO;

        long minutesBeforeDeparture = Duration.between(cancelledAt, departureDateTime).toMinutes();
        BigDecimal percent;

        if (minutesBeforeDeparture >= 48L * 60L) {
            percent = new BigDecimal("0.90");
        } else if (minutesBeforeDeparture >= 24L * 60L) {
            percent = new BigDecimal("0.75");
        } else if (minutesBeforeDeparture >= 0) {
            percent = new BigDecimal("0.50");
        } else {
            percent = BigDecimal.ZERO;
        }

        return totalFare.multiply(percent).setScale(2, RoundingMode.HALF_UP);
    }
}

