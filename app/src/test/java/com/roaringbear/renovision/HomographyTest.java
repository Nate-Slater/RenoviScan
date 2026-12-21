package com.roaringbear.renovision;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

public class HomographyTest {
    @Test
    public void unitSquareIdentityMapsWithoutDistortion() {
        double[] h = Homography.fromUnitSquare(0, 0, 1, 0, 1, 1, 0, 1);
        assertArrayEquals(new double[]{1, 0, 0, 0, 1, 0, 0, 0, 1}, h, 0.000001);
        assertArrayEquals(new double[]{0.25, 0.75}, Homography.map(h, 0.25, 0.75),
                0.000001);
    }

    @Test
    public void knownTrapezoidMapsCornersAndCenter() {
        double[] h = Homography.fromUnitSquare(100, 400, 500, 400, 420, 220, 180, 220);
        double[][] source = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
        double[][] target = {{100, 400}, {500, 400}, {420, 220}, {180, 220}};
        for (int i = 0; i < 4; i++) {
            assertArrayEquals(target[i], Homography.map(h, source[i][0], source[i][1]),
                    0.0001);
        }
        assertArrayEquals(new double[]{300, 287.5}, Homography.map(h, 0.5, 0.5), 0.0001);
    }

    @Test
    public void degenerateCornersAreRejected() {
        try {
            Homography.fromUnitSquare(10, 10, 10, 10, 10, 10, 10, 10);
            fail("Expected degenerate corners to fail");
        } catch (IllegalArgumentException expected) {
            assertEquals("Floor corners do not define a valid plane", expected.getMessage());
        }
    }

    @Test
    public void malformedPointArraysAreRejected() {
        try {
            Homography.solve(new double[7], new double[8]);
            fail("Expected wrong source size to fail");
        } catch (IllegalArgumentException expected) {
            assertEquals("Exactly four point pairs are required", expected.getMessage());
        }
        try {
            Homography.solve(new double[8], new double[6]);
            fail("Expected wrong destination size to fail");
        } catch (IllegalArgumentException expected) {
            assertEquals("Exactly four point pairs are required", expected.getMessage());
        }
    }
}
