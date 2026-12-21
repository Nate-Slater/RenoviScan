package com.roaringbear.renovision;

/** Immutable, local planning estimate. Prices are USD and exclude tax. */
public final class Estimate {
    public final double area;
    public final double purchaseArea;
    public final double materialCost;
    public final double suppliesCost;
    public final double toolAllowance;
    public final double total;

    public Estimate(double area, double purchaseArea, double materialCost,
                    double suppliesCost, double toolAllowance) {
        this.area = area;
        this.purchaseArea = purchaseArea;
        this.materialCost = materialCost;
        this.suppliesCost = suppliesCost;
        this.toolAllowance = toolAllowance;
        this.total = materialCost + suppliesCost + toolAllowance;
    }
}
