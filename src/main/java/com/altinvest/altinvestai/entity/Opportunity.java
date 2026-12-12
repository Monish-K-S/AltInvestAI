package com.altinvest.altinvestai.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "opportunities")
public class Opportunity {

    @Id
    @Column(length = 16, nullable = false, updatable = false)
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(name = "unit_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "units_left", nullable = false)
    private int unitsLeft;

    @Column(name = "expected_return_min", nullable = false)
    private int expectedReturnMin;

    @Column(name = "expected_return_max", nullable = false)
    private int expectedReturnMax;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 8)
    private Risk risk;

    @Column(name = "lock_in_months", nullable = false)
    private int lockInMonths;

    @Column(name = "exit_description", nullable = false, columnDefinition = "text")
    private String exitDescription;

    protected Opportunity() { }

    public Opportunity(String id, String name, BigDecimal unitPrice, int unitsLeft,
                       int expectedReturnMin, int expectedReturnMax, Risk risk,
                       int lockInMonths, String exitDescription) {
        this.id = id;
        this.name = name;
        this.unitPrice = unitPrice;
        this.unitsLeft = unitsLeft;
        this.expectedReturnMin = expectedReturnMin;
        this.expectedReturnMax = expectedReturnMax;
        this.risk = risk;
        this.lockInMonths = lockInMonths;
        this.exitDescription = exitDescription;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getUnitsLeft() { return unitsLeft; }
    public int getExpectedReturnMin() { return expectedReturnMin; }
    public int getExpectedReturnMax() { return expectedReturnMax; }
    public Risk getRisk() { return risk; }
    public int getLockInMonths() { return lockInMonths; }
    public String getExitDescription() { return exitDescription; }
}
