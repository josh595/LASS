package operation;

public class MatrixOperations {

    public static double[][] parseMatrix(String input) {
        return parseMatrix(input, false);
    }

    // fillMissing: a short row is completed with zeros
    public static double[][] parseMatrix(String input, boolean fillMissing) {
        input = input.trim();
        if (!input.startsWith("{") || !input.endsWith("}")) {
            throw new IllegalArgumentException(
                    "Matrix must start with { and end with }."
            );
        }

        input = input.substring(1, input.length() - 1).trim();
        if (input.isEmpty()) {
            throw new IllegalArgumentException("Matrix cannot be empty.");
        }

        String[] rows = input.split(";", -1);
        int rowCount = rows.length;
        int columnCount = rows[0].split(",", -1).length;
        if (fillMissing) {
            for (String row : rows) {
                columnCount = Math.max(columnCount, row.split(",", -1).length);
            }
        }

        double[][] matrix = new double[rowCount][columnCount];
        for (int i = 0; i < rowCount; i++) {
            String[] values = rows[i].split(",", -1);
            if (!fillMissing && values.length != columnCount) {
                throw new IllegalArgumentException(
                        "All rows must have the same number of columns."
                );
            }
            for (int j = 0; j < values.length; j++) {
                String value = values[j].trim().replaceFirst("^([+-])\\s+", "$1");
                if (value.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Matrix contains an empty value."
                    );
                }
                matrix[i][j] = Double.parseDouble(value);
                if (!Double.isFinite(matrix[i][j])) {
                    throw new IllegalArgumentException(
                            "Matrix values must be finite numbers."
                    );
                }
            }
        }
        return matrix;
    }

    public static double[][] addition(double[][] A, double[][] B) {
        checkSameDimensions(A, B);
        double[][] result = new double[A.length][A[0].length];
        for (int i = 0; i < A.length; i++) {
            for (int j = 0; j < A[0].length; j++) {
                result[i][j] = A[i][j] + B[i][j];
            }
        }
        return result;
    }

    public static double[][] subtraction(double[][] A, double[][] B) {
        checkSameDimensions(A, B);
        double[][] result = new double[A.length][A[0].length];
        for (int i = 0; i < A.length; i++) {
            for (int j = 0; j < A[0].length; j++) {
                result[i][j] = A[i][j] - B[i][j];
            }
        }
        return result;
    }

    public static double[][] multiplication(double[][] A, double[][] B) {
        if (A[0].length != B.length) {
            throw new IllegalArgumentException(
                    "Columns of A must equal rows of B. A is "
                            + size(A) + ", B is " + size(B) + "."
            );
        }
        double[][] result = new double[A.length][B[0].length];
        for (int i = 0; i < A.length; i++) {
            for (int j = 0; j < B[0].length; j++) {

                for (int k = 0; k < A[0].length; k++) {
                    result[i][j] += A[i][k] * B[k][j];
                }
            }
        }
        return result;
    }

    public static double[][] scalarMultiplication(double scalar, double[][] A) {
        double[][] result = new double[A.length][A[0].length];
        for (int i = 0; i < A.length; i++) {
            for (int j = 0; j < A[0].length; j++) {
                result[i][j] = scalar * A[i][j];
            }
        }
        return result;
    }

    public static double[][] scalarAddition(double scalar, double[][] A) {
        double[][] result = new double[A.length][A[0].length];
        for (int i = 0; i < A.length; i++) {
            for (int j = 0; j < A[0].length; j++) {
                result[i][j] = scalar + A[i][j];
            }
        }
        return result;
    }

    public static double[][] transpose(double[][] A) {
        double[][] result = new double[A[0].length][A.length];
        for (int i = 0; i < A.length; i++) {
            for (int j = 0; j < A[0].length; j++) {
                result[j][i] = A[i][j];
            }
        }
        return result;
    }

    public static double[][] division(double[][] A, double[][] B) {
        if (B.length != B[0].length || A[0].length != B.length) {
            throw new IllegalArgumentException(
                    "To divide, B must be square and match the columns of A. A is "
                            + size(A) + ", B is " + size(B) + "."
            );
        }
        double[][] result = multiplication(A, inverse(B));

        // Remove tiny rounding errors
        for (double[] row : result) {
            for (int j = 0; j < row.length; j++) {
                row[j] = Math.rint(row[j] * 1e10) / 1e10;
            }
        }
        return result;
    }

    public static double[][] scalarDivision(double[][] A, double scalar) {
        double[][] result = new double[A.length][A[0].length];
        for (int i = 0; i < A.length; i++) {
            for (int j = 0; j < A[0].length; j++) {
                result[i][j] = A[i][j] / scalar;
            }
        }
        return result;
    }

    // Gauss-Jordan on [M | identity]
    private static double[][] inverse(double[][] M) {
        int n = M.length;
        double[][] a = new double[n][2 * n];
        for (int i = 0; i < n; i++) {
            System.arraycopy(M[i], 0, a[i], 0, n);
            a[i][n + i] = 1;
        }
        for (int col = 0; col < n; col++) {
            int best = col;
            for (int r = col + 1; r < n; r++) {
                if (Math.abs(a[r][col]) > Math.abs(a[best][col])) {
                    best = r;
                }
            }
            if (Math.abs(a[best][col]) < 1e-10) {
                throw new IllegalArgumentException(
                        "Cannot divide: the second matrix has no inverse."
                );
            }
            double[] temp = a[col];
            a[col] = a[best];
            a[best] = temp;

            double pivot = a[col][col];
            for (int j = 0; j < 2 * n; j++) {
                a[col][j] /= pivot;
            }
            for (int r = 0; r < n; r++) {
                if (r == col) {
                    continue;
                }
                double factor = a[r][col];
                for (int j = 0; j < 2 * n; j++) {
                    a[r][j] -= factor * a[col][j];
                }
            }
        }
        double[][] result = new double[n][];
        for (int i = 0; i < n; i++) {
            result[i] = java.util.Arrays.copyOfRange(a[i], n, 2 * n);
        }
        return result;
    }

    private static String size(double[][] A) {
        return A.length + "×" + A[0].length;
    }

    private static void checkSameDimensions(double[][] A, double[][] B) {
        if (A.length != B.length || A[0].length != B[0].length) {
            throw new IllegalArgumentException(
                    "Matrices must have the same dimensions. A is "
                            + size(A) + ", B is " + size(B) + "."
            );
        }
    }

    public static String formatNumber(double v) {
        return java.math.BigDecimal.valueOf(v).stripTrailingZeros().toPlainString();
    }

    public static String bracketMatrix(double[][] matrix) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < matrix.length; i++) {
            if (i > 0) result.append("\n");
            result.append("[");
            for (int j = 0; j < matrix[i].length; j++) {
                if (j > 0) result.append(" ");
                result.append(formatNumber(matrix[i][j]));
            }
            result.append("]");
        }
        return result.toString();
    }

    public static String displayMatrix(double[][] matrix) {
        StringBuilder result = new StringBuilder("{");
        for (int i = 0; i < matrix.length; i++) {
            if (i > 0) result.append(";");
            for (int j = 0; j < matrix[i].length; j++) {
                if (j > 0) result.append(",");
                result.append(formatNumber(matrix[i][j]));
            }
        }
        return result.append("}").toString();
    }
}