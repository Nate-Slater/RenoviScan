package com.roaringbear.renovision;

/** Pure calculation logic, separated from Android so it can be tested directly. */
public final class EstimateEngine {
    private EstimateEngine() {}

    public static Estimate calculate(Material material, double widthFeet,
                                     double depthFeet, double wastePercent,
                                     double unitPrice) {
        if (material == null) throw new IllegalArgumentException("Choose a material");
        if (!isDimension(widthFeet) || !isDimension(depthFeet)) {
            throw new IllegalArgumentException("Width and depth must be between 0.1 and 500 feet");
        }
        if (!isFinite(wastePercent) || wastePercent < 0 || wastePercent > 50) {
            throw new IllegalArgumentException("Waste allowance must be between 0% and 50%");
        }
        if (!isFinite(unitPrice) || unitPrice <= 0 || unitPrice > 1000) {
            throw new IllegalArgumentException("Material price must be between $0.01 and $1,000 per sq ft");
        }
        double area = widthFeet * depthFeet;
        double purchaseArea = area * (1 + wastePercent / 100.0);
        double materialCost = purchaseArea * unitPrice;
        double suppliesCost = purchaseArea * material.suppliesRate;
        return new Estimate(area, purchaseArea, materialCost, suppliesCost,
                material.toolAllowance);
    }

    private static boolean isDimension(double value) {
        return isFinite(value) && value >= 0.1 && value <= 500;
    }

    private static boolean isFinite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }
}
