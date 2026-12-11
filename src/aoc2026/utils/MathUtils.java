package aoc2026.utils;

import java.math.BigInteger;
import java.util.Collection;

/**
 * Utilitaires mathématiques pour AOC.
 * GCD, LCM, modular arithmetic, combinatorics.
 */
public class MathUtils {

    // ========== GCD / LCM ==========

    public static long gcd(long a, long b) {
        a = Math.abs(a);
        b = Math.abs(b);
        while (b != 0) {
            long temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }

    /** PPCM ; vaut 0 si a ou b vaut 0. */
    public static long lcm(long a, long b) {
        if (a == 0 || b == 0) return 0;
        return Math.abs(a / gcd(a, b) * b);
    }

    /** PGCD de plusieurs valeurs (0 pour une liste vide, élément neutre). */
    public static long gcd(long... values) {
        long result = 0;
        for (long v : values) {
            result = gcd(result, v);
        }
        return result;
    }

    /** PPCM de plusieurs valeurs (1 pour une liste vide, élément neutre, comme lcm(Collection)). */
    public static long lcm(long... values) {
        long result = 1;
        for (long v : values) {
            result = lcm(result, v);
        }
        return result;
    }

    public static long lcm(Collection<Long> values) {
        return values.stream().reduce(1L, MathUtils::lcm);
    }

    // ========== MODULAR ARITHMETIC ==========

    /**
     * Modulo positif (contrairement à % qui peut être négatif).
     */
    public static long mod(long a, long m) {
        return Math.floorMod(a, m);   // ((a % m) + m) % m déborderait pour m > Long.MAX_VALUE / 2
    }

    public static int mod(int a, int m) {
        return Math.floorMod(a, m);
    }

    /**
     * Produit modulaire (a * b) mod m, dans [0, m[, sans débordement même pour m proche de Long.MAX_VALUE.
     */
    public static long mulMod(long a, long b, long m) {
        a = mod(a, m);
        b = mod(b, m);
        if (Math.multiplyHigh(a, b) == 0 && a * b >= 0) {
            return (a * b) % m;
        }
        return BigInteger.valueOf(a).multiply(BigInteger.valueOf(b)).mod(BigInteger.valueOf(m)).longValue();
    }

    /**
     * Exponentiation modulaire rapide: (base^exp) % mod, dans [0, mod[.
     * Pas de débordement, même pour mod > 3·10^9 ; base peut être négative.
     */
    public static long modPow(long base, long exp, long mod) {
        if (exp < 0) throw new IllegalArgumentException("Exposant négatif : " + exp);
        long result = mod(1, mod);
        base = mod(base, mod);
        while (exp > 0) {
            if ((exp & 1) == 1) {
                result = mulMod(result, base, mod);
            }
            exp >>= 1;
            base = mulMod(base, base, mod);
        }
        return result;
    }

    /**
     * Inverse modulaire : x tel que a*x ≡ 1 (mod m), dans [0, m[.
     * Valable pour tout m (premier ou non) dès que gcd(a, m) = 1 (Euclide étendu).
     * @throws ArithmeticException si a n'est pas inversible modulo m
     */
    public static long modInverse(long a, long m) {
        long[] ext = extendedGcd(mod(a, m), m);
        if (ext[0] != 1) {
            throw new ArithmeticException(a + " n'est pas inversible modulo " + m);
        }
        return mod(ext[1], m);
    }

    /**
     * Extended Euclidean Algorithm.
     * Returns [gcd, x, y] where ax + by = gcd(a,b)
     */
    public static long[] extendedGcd(long a, long b) {
        if (b == 0) {
            return new long[]{a, 1, 0};
        }
        long[] result = extendedGcd(b, a % b);
        long gcd = result[0];
        long x = result[2];
        long y = result[1] - (a / b) * result[2];
        return new long[]{gcd, x, y};
    }

    // ========== CHINESE REMAINDER THEOREM ==========

    /**
     * Chinese Remainder Theorem pour 2 congruences.
     * Trouve x tel que x ≡ a1 (mod m1) et x ≡ a2 (mod m2)
     */
    public static long crt(long a1, long m1, long a2, long m2) {
        a1 = mod(a1, m1);
        a2 = mod(a2, m2);
        long[] ext = extendedGcd(m1, m2);
        long gcd = ext[0];
        if ((a2 - a1) % gcd != 0) {
            throw new IllegalArgumentException("No solution exists");
        }
        long m2g = m2 / gcd;
        // k = (a2 - a1)/gcd * inverse(m1/gcd) mod m2/gcd, calculé sans débordement
        long k = mulMod((a2 - a1) / gcd, ext[1], m2g);
        return a1 + m1 * k;   // < m1 * m2g = lcm : pas de débordement si le lcm tient dans un long
    }

    /**
     * CRT pour plusieurs congruences.
     */
    public static long crt(long[] remainders, long[] moduli) {
        long result = remainders[0];
        long mod = moduli[0];
        for (int i = 1; i < remainders.length; i++) {
            result = crt(result, mod, remainders[i], moduli[i]);
            mod = lcm(mod, moduli[i]);
        }
        return result;
    }

    // ========== COMBINATORICS ==========

    public static long factorial(int n) {
        long result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }

    public static BigInteger factorialBig(int n) {
        BigInteger result = BigInteger.ONE;
        for (int i = 2; i <= n; i++) {
            result = result.multiply(BigInteger.valueOf(i));
        }
        return result;
    }

    /**
     * Coefficient binomial C(n, k) = n! / (k! * (n-k)!)
     */
    public static long binomial(int n, int k) {
        if (k > n - k) k = n - k;
        long result = 1;
        for (int i = 0; i < k; i++) {
            result = result * (n - i) / (i + 1);
        }
        return result;
    }

    public static BigInteger binomialBig(int n, int k) {
        if (k > n - k) k = n - k;
        BigInteger result = BigInteger.ONE;
        for (int i = 0; i < k; i++) {
            result = result.multiply(BigInteger.valueOf(n - i))
                          .divide(BigInteger.valueOf(i + 1));
        }
        return result;
    }

    // ========== LINEAR ALGEBRA ==========

    /**
     * Résout un système 2x2 par la règle de Cramer.
     * a1*x + b1*y = c1
     * a2*x + b2*y = c2
     * @return [x, y] ou null si pas de solution
     */
    public static long[] solveLinear2x2(long a1, long b1, long c1, long a2, long b2, long c2) {
        long det = a1 * b2 - a2 * b1;
        if (det == 0) return null;

        long detX = c1 * b2 - c2 * b1;
        long detY = a1 * c2 - a2 * c1;

        if (detX % det != 0 || detY % det != 0) {
            return null; // Pas de solution entière
        }

        return new long[]{detX / det, detY / det};
    }

    // ========== LINEAR PROGRAMMING (SIMPLEX) ==========

    /** En dessous de cette valeur absolue, un coefficient du simplexe est considéré comme nul. */
    private static final double SIMPLEX_EPS = 1e-9;

    /**
     * Résout un problème de programmation linéaire par la méthode du Simplex.
     * Minimise sum(x) sous les contraintes Ax = b, x >= 0.
     *
     * @param A matrice des contraintes (m lignes, n colonnes)
     * @param b vecteur des contraintes (m éléments)
     * @return solution optimale x (n éléments), ou null si pas de solution (infaisable ou non borné)
     */
    public static double[] simplex(double[][] A, double[] b) {
        double[] ones = new double[A[0].length];
        java.util.Arrays.fill(ones, 1.0);
        return simplex(A, b, ones);
    }

    /**
     * Simplex avec objectif personnalisé, en deux phases (variables artificielles, règle de Bland).
     * Minimise c'x sous les contraintes Ax = b, x >= 0.
     *
     * @return solution optimale x (n éléments), ou null si pas de solution (infaisable ou non borné)
     */
    public static double[] simplex(double[][] A, double[] b, double[] c) {
        int m = A.length;
        int n = A[0].length;
        int totalVars = n + m;

        // Phase 1 : une variable artificielle par ligne (b ramené >= 0), on minimise leur somme
        double[][] tableau = new double[m + 1][totalVars + 1];
        for (int i = 0; i < m; i++) {
            double sign = b[i] >= 0 ? 1 : -1;
            for (int j = 0; j < n; j++) {
                tableau[i][j] = sign * A[i][j];
            }
            tableau[i][n + i] = 1;
            tableau[i][totalVars] = sign * b[i];
        }
        // Ligne objectif = somme des artificielles, exprimée hors base (coût réduit nul pour les artificielles)
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                tableau[m][j] -= tableau[i][j];
            }
            tableau[m][totalVars] -= tableau[i][totalVars];
        }

        int[] basis = new int[m];
        for (int i = 0; i < m; i++) {
            basis[i] = n + i;
        }

        runSimplex(tableau, basis, totalVars);   // jamais non borné : la somme des artificielles est >= 0

        double scale = 1;
        for (double v : b) scale = Math.max(scale, Math.abs(v));
        if (-tableau[m][totalVars] > 1e-7 * scale) {
            return null; // Infaisable : les artificielles ne peuvent pas toutes s'annuler
        }

        // Sortir de la base les artificielles restantes (dégénérées, à 0) ; une ligne sans pivot possible est redondante
        for (int i = 0; i < m; i++) {
            if (basis[i] >= n) {
                for (int j = 0; j < n; j++) {
                    if (Math.abs(tableau[i][j]) > SIMPLEX_EPS) {
                        pivot(tableau, basis, i, j);
                        break;
                    }
                }
            }
        }

        // Phase 2 : objectif c sur les seules variables originales
        double[][] tableau2 = new double[m + 1][n + 1];
        for (int i = 0; i < m; i++) {
            System.arraycopy(tableau[i], 0, tableau2[i], 0, n);
            tableau2[i][n] = tableau[i][totalVars];
        }
        System.arraycopy(c, 0, tableau2[m], 0, n);
        for (int i = 0; i < m; i++) {
            if (basis[i] < n) {
                double coef = tableau2[m][basis[i]];
                for (int j = 0; j <= n; j++) {
                    tableau2[m][j] -= coef * tableau2[i][j];
                }
            }
        }

        if (!runSimplex(tableau2, basis, n)) {
            return null; // Non borné
        }

        double[] solution = new double[n];
        for (int i = 0; i < m; i++) {
            if (basis[i] < n) {
                solution[basis[i]] = tableau2[i][n];
            }
        }
        return solution;
    }

    /**
     * Itère jusqu'à l'optimum. Règle de Bland (plus petit indice entrant, puis sortant) :
     * pas de cyclage sur les problèmes dégénérés.
     * @return false si le problème est non borné
     */
    private static boolean runSimplex(double[][] tableau, int[] basis, int numVars) {
        int m = basis.length;
        int lastCol = tableau[0].length - 1;

        while (true) {
            int pivotCol = -1;
            for (int j = 0; j < numVars; j++) {
                if (tableau[m][j] < -SIMPLEX_EPS) {
                    pivotCol = j;
                    break;
                }
            }
            if (pivotCol == -1) {
                return true;
            }

            int pivotRow = -1;
            double minRatio = Double.MAX_VALUE;
            for (int i = 0; i < m; i++) {
                if (tableau[i][pivotCol] > SIMPLEX_EPS) {
                    double ratio = tableau[i][lastCol] / tableau[i][pivotCol];
                    if (ratio < minRatio - SIMPLEX_EPS
                            || (ratio < minRatio + SIMPLEX_EPS && basis[i] < basis[pivotRow])) {
                        minRatio = Math.min(minRatio, ratio);
                        pivotRow = i;
                    }
                }
            }
            if (pivotRow == -1) {
                return false;
            }
            pivot(tableau, basis, pivotRow, pivotCol);
        }
    }

    private static void pivot(double[][] tableau, int[] basis, int pivotRow, int pivotCol) {
        int lastCol = tableau[0].length - 1;
        basis[pivotRow] = pivotCol;
        double pivotVal = tableau[pivotRow][pivotCol];
        for (int j = 0; j <= lastCol; j++) {
            tableau[pivotRow][j] /= pivotVal;
        }
        for (int i = 0; i < tableau.length; i++) {
            if (i != pivotRow) {
                double factor = tableau[i][pivotCol];
                if (factor != 0) {
                    for (int j = 0; j <= lastCol; j++) {
                        tableau[i][j] -= factor * tableau[pivotRow][j];
                    }
                }
            }
        }
    }

    // ========== NUMBER THEORY ==========

    public static boolean isPrime(long n) {
        if (n < 2) return false;
        if (n == 2) return true;
        if (n % 2 == 0) return false;
        for (long i = 3; i * i <= n; i += 2) {
            if (n % i == 0) return false;
        }
        return true;
    }

    /**
     * Triangle number: 1 + 2 + ... + n = n*(n+1)/2
     */
    public static long triangleNumber(long n) {
        return n * (n + 1) / 2;
    }

    /**
     * Somme des carrés: 1² + 2² + ... + n²
     */
    public static long sumOfSquares(long n) {
        return n * (n + 1) * (2 * n + 1) / 6;
    }

    // ========== MISC ==========

    /**
     * Signe: -1, 0, ou 1
     */
    public static int sign(long n) {
        return Long.compare(n, 0);
    }

    public static int sign(int n) {
        return Integer.compare(n, 0);
    }

    /**
     * Clamp une valeur entre min et max
     */
    public static long clamp(long value, long min, long max) {
        return Math.max(min, Math.min(max, value));
    }

    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
