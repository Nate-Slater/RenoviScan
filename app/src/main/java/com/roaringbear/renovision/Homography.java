package com.roaringbear.renovision;

/** Perspective mapping between a unit square and a user-aligned floor quad. */
public final class Homography {
    private Homography() {}

    /** Returns [a,b,c,d,e,f,g,h,1] for x'=(ax+by+c)/(gx+hy+1). */
    public static double[] fromUnitSquare(
            double x0, double y0, double x1, double y1,
            double x2, double y2, double x3, double y3) {
        double[] src = {0, 0, 1, 0, 1, 1, 0, 1};
        double[] dst = {x0, y0, x1, y1, x2, y2, x3, y3};
        return solve(src, dst);
    }

    public static double[] solve(double[] src, double[] dst) {
        if (src.length != 8 || dst.length != 8) {
            throw new IllegalArgumentException("Exactly four point pairs are required");
        }
        double[][] a = new double[8][9];
        for (int i = 0; i < 4; i++) {
            double x = src[i * 2];
            double y = src[i * 2 + 1];
            double u = dst[i * 2];
            double v = dst[i * 2 + 1];
            int r = i * 2;
            a[r][0] = x;
            a[r][1] = y;
            a[r][2] = 1;
            a[r][6] = -x * u;
            a[r][7] = -y * u;
            a[r][8] = u;
            a[r + 1][3] = x;
            a[r + 1][4] = y;
            a[r + 1][5] = 1;
            a[r + 1][6] = -x * v;
            a[r + 1][7] = -y * v;
            a[r + 1][8] = v;
        }
        for (int col = 0; col < 8; col++) {
            int pivot = col;
            for (int row = col + 1; row < 8; row++) {
                if (Math.abs(a[row][col]) > Math.abs(a[pivot][col])) pivot = row;
            }
            if (Math.abs(a[pivot][col]) < 1e-10) {
                throw new IllegalArgumentException("Floor corners do not define a valid plane");
            }
            double[] tmp = a[col];
            a[col] = a[pivot];
            a[pivot] = tmp;
            double divisor = a[col][col];
            for (int j = col; j < 9; j++) a[col][j] /= divisor;
            for (int row = 0; row < 8; row++) {
                if (row == col) continue;
                double factor = a[row][col];
                for (int j = col; j < 9; j++) a[row][j] -= factor * a[col][j];
            }
        }
        return new double[]{
                a[0][8], a[1][8], a[2][8], a[3][8],
                a[4][8], a[5][8], a[6][8], a[7][8], 1
        };
    }

    public static double[] map(double[] h, double x, double y) {
        double denominator = h[6] * x + h[7] * y + h[8];
        if (Math.abs(denominator) < 1e-10) {
            throw new IllegalArgumentException("Point is outside the projectable plane");
        }
        return new double[]{
                (h[0] * x + h[1] * y + h[2]) / denominator,
                (h[3] * x + h[4] * y + h[5]) / denominator
        };
    }
}
