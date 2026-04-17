package com.trainreservation.model;

import java.math.BigDecimal;

public class FareConfig {
    private Long config_id;
    private String train_type;
    private String class_type;
    private BigDecimal base_rate_per_km;
    private BigDecimal class_multiplier;

    public FareConfig() {
    }

    public Long getConfig_id() {
        return config_id;
    }

    public void setConfig_id(Long config_id) {
        this.config_id = config_id;
    }

    public String getTrain_type() {
        return train_type;
    }

    public void setTrain_type(String train_type) {
        this.train_type = train_type;
    }

    public String getClass_type() {
        return class_type;
    }

    public void setClass_type(String class_type) {
        this.class_type = class_type;
    }

    public BigDecimal getBase_rate_per_km() {
        return base_rate_per_km;
    }

    public void setBase_rate_per_km(BigDecimal base_rate_per_km) {
        this.base_rate_per_km = base_rate_per_km;
    }

    public BigDecimal getClass_multiplier() {
        return class_multiplier;
    }

    public void setClass_multiplier(BigDecimal class_multiplier) {
        this.class_multiplier = class_multiplier;
    }
}

