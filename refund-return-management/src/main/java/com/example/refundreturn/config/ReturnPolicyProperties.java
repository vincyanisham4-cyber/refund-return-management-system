package com.example.refundreturn.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Binds to `app.return-policy.*` in application.yml so the return
 * window and restocking fee are configurable without a code change.
 */
@Component
@ConfigurationProperties(prefix = "app.return-policy")
public class ReturnPolicyProperties {

    /** Number of days after delivery a return may be requested. */
    private int windowDays = 30;

    /** Restocking fee applied when the item condition is DAMAGED, as a fraction (0.15 = 15%). */
    private BigDecimal damagedRestockingFeeRate = new BigDecimal("0.15");

    public int getWindowDays() {
        return windowDays;
    }

    public void setWindowDays(int windowDays) {
        this.windowDays = windowDays;
    }

    public BigDecimal getDamagedRestockingFeeRate() {
        return damagedRestockingFeeRate;
    }

    public void setDamagedRestockingFeeRate(BigDecimal damagedRestockingFeeRate) {
        this.damagedRestockingFeeRate = damagedRestockingFeeRate;
    }
}
