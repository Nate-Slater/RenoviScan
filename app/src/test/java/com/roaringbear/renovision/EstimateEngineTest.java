package com.roaringbear.renovision;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

public class EstimateEngineTest {
    private final Material composite = MaterialCatalog.all().get(2);

    @Test
    public void calculatesAreaWasteMaterialSuppliesAndTotal() {
        Estimate estimate = EstimateEngine.calculate(composite, 12, 10, 10, 7.50);

        assertEquals(120.0, estimate.area, 0.0001);
        assertEquals(132.0, estimate.purchaseArea, 0.0001);
        assertEquals(990.0, estimate.materialCost, 0.0001);
        assertEquals(132.0 * composite.suppliesRate, estimate.suppliesCost, 0.0001);
        assertEquals(composite.toolAllowance, estimate.toolAllowance, 0.0001);
        assertEquals(estimate.materialCost + estimate.suppliesCost + estimate.toolAllowance,
                estimate.total, 0.0001);
    }

    @Test
    public void acceptsDocumentedBoundaries() {
        Estimate low = EstimateEngine.calculate(composite, 0.1, 0.1, 0, 0.01);
        Estimate high = EstimateEngine.calculate(composite, 500, 500, 50, 1000);
        assertEquals(0.01, low.area, 0.0001);
        assertEquals(375000.0, high.purchaseArea, 0.0001);
    }

    @Test
    public void rejectsInvalidDimensions() {
        assertInvalid("Width and depth must be between 0.1 and 500 feet",
                composite, 0.09, 10, 10, 7.5);
        assertInvalid("Width and depth must be between 0.1 and 500 feet",
                composite, 10, 500.01, 10, 7.5);
        assertInvalid("Width and depth must be between 0.1 and 500 feet",
                composite, Double.NaN, 10, 10, 7.5);
        assertInvalid("Width and depth must be between 0.1 and 500 feet",
                composite, 10, Double.POSITIVE_INFINITY, 10, 7.5);
    }

    @Test
    public void rejectsInvalidWaste() {
        assertInvalid("Waste allowance must be between 0% and 50%",
                composite, 12, 10, -0.01, 7.5);
        assertInvalid("Waste allowance must be between 0% and 50%",
                composite, 12, 10, 50.01, 7.5);
        assertInvalid("Waste allowance must be between 0% and 50%",
                composite, 12, 10, Double.NaN, 7.5);
    }

    @Test
    public void rejectsInvalidPricesAndMissingMaterial() {
        assertInvalid("Material price must be between $0.01 and $1,000 per sq ft",
                composite, 12, 10, 10, 0);
        assertInvalid("Material price must be between $0.01 and $1,000 per sq ft",
                composite, 12, 10, 10, 1000.01);
        assertInvalid("Material price must be between $0.01 and $1,000 per sq ft",
                composite, 12, 10, 10, Double.NEGATIVE_INFINITY);
        try {
            EstimateEngine.calculate(null, 12, 10, 10, 7.5);
            fail("Expected missing material to fail");
        } catch (IllegalArgumentException expected) {
            assertEquals("Choose a material", expected.getMessage());
        }
    }

    private static void assertInvalid(String message, Material material, double width,
                                      double depth, double waste, double price) {
        try {
            EstimateEngine.calculate(material, width, depth, waste, price);
            fail("Expected invalid input to fail");
        } catch (IllegalArgumentException expected) {
            assertEquals(message, expected.getMessage());
        }
    }
}
