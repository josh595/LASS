package operation;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class RREFOperation {

    private static final double ZERO = 1e-10;
    public static double[][] reduce(double[][] A) {
        return reduce(A, new StringBuilder());
    }

    public static double[][] reduce(double[][] A, StringBuilder steps) {
        int rows = A.length;
        int cols = A[0].length;
        double[][] m = new double[rows][];
        for (int i = 0; i < rows; i++) {
            m[i] = A[i].clone();
        }
        record(steps, "Start", m);

        int[] pivotColumns = new int[rows];
        int rank = 0;

        for (int col = 0; col < cols && rank < rows; col++) {
            int best = rank;
            for (int r = rank + 1; r < rows; r++) {
                if (Math.abs(m[r][col]) > Math.abs(m[best][col])) {
                    best = r;
                }
            }
            if (Math.abs(m[best][col]) < ZERO) {
                continue;
            }
            if (best != rank) {
                double[] temp = m[rank];
                m[rank] = m[best];
                m[best] = temp;
                record(steps, "Swap R" + (rank + 1) + " and R" + (best + 1), m);
            }
            for (int r = rank + 1; r < rows; r++) {
                eliminate(m, r, rank, col, steps);
            }
            pivotColumns[rank] = col;
            rank++;
        }
        steps.append("Row echelon form reached.\n\n");

        for (int p = rank - 1; p >= 0; p--) {
            int col = pivotColumns[p];
            double pivot = m[p][col];
            if (pivot != 1) {
                for (int j = col; j < cols; j++) {
                    m[p][j] /= pivot;
                }
                record(steps, "R" + (p + 1) + " = R" + (p + 1) + " / (" + number(pivot) + ")", m);
            }
            for (int r = p - 1; r >= 0; r--) {
                eliminate(m, r, p, col, steps);
            }
        }

        for (double[] row : m) {
            for (int j = 0; j < cols; j++) {
                row[j] = Math.rint(row[j] * 1e10) / 1e10;
            }
        }
        return m;
    }

    private static void eliminate(double[][] m, int target, int pivotRow, int col,
                                  StringBuilder steps) {
        if (Math.abs(m[target][col]) < ZERO) {
            m[target][col] = 0;
            return;
        }
        double factor = m[target][col] / m[pivotRow][col];
        for (int j = 0; j < m[target].length; j++) {
            m[target][j] -= factor * m[pivotRow][j];
        }
        m[target][col] = 0;
        record(steps, "R" + (target + 1) + " = R" + (target + 1)
                + " - (" + number(factor) + ")R" + (pivotRow + 1), m);
    }

    private static void record(StringBuilder steps, String title, double[][] m) {
        steps.append(title).append('\n').append(format(m)).append('\n');
    }

    public static String format(double[][] m) {
        StringBuilder text = new StringBuilder();
        for (double[] row : m) {
            text.append('[');
            for (double value : row) {
                text.append(String.format(" %9s", number(value)));
            }
            text.append(" ]\n");
        }
        return text.toString();
    }

    private static String number(double v) {
        return BigDecimal.valueOf(v).setScale(4, RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString();
    }
}
