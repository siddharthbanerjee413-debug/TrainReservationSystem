package com.trainreservation.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Cancellation {
    private Long cancel_id;
    private String pnr;
    private Timestamp cancelled_at;
    private BigDecimal refund_amount;
    private String refund_status;

    public Cancellation() {
    }

    public Long getCancel_id() {
        return cancel_id;
    }

    public void setCancel_id(Long cancel_id) {
        this.cancel_id = cancel_id;
    }

    public String getPnr() {
        return pnr;
    }

    public void setPnr(String pnr) {
        this.pnr = pnr;
    }

    public Timestamp getCancelled_at() {
        return cancelled_at;
    }

    public void setCancelled_at(Timestamp cancelled_at) {
        this.cancelled_at = cancelled_at;
    }

    public BigDecimal getRefund_amount() {
        return refund_amount;
    }

    public void setRefund_amount(BigDecimal refund_amount) {
        this.refund_amount = refund_amount;
    }

    public String getRefund_status() {
        return refund_status;
    }

    public void setRefund_status(String refund_status) {
        this.refund_status = refund_status;
    }
}

