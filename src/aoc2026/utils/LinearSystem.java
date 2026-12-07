package aoc2026.utils;

import java.util.*;

/**
 * Système d'équations linéaires à inconnues nommées (n'importe quel type : String, Integer, Point2D...),
 * résolu par pivot de Gauss-Jordan en double (pivot partiel).
 *
 * Chaque équation s'écrit : somme(coefficient * inconnue) = second membre.
 * Plusieurs seconds membres sont possibles (ex. un pour x et un pour y) : ils partagent la même matrice
 * et sont résolus en une seule passe.
 *
 * Le système peut avoir trop d'équations (redondantes) ou pas assez : la solution indique quelles
 * inconnues sont déterminées de façon unique, et si le système est cohérent.
 *
 * <pre>
 *   LinearSystem&lt;String&gt; sys = new LinearSystem&lt;&gt;(2);          // 2 seconds membres
 *   sys.equation().plus("A", 2).minus("B").equalsTo(10, 4);    // 2A - B = (10, 4)
 *   sys.equation().plus("B").equalsTo(2, 2);                   //      B = (2, 2)
 *   LinearSystem.Solution&lt;String&gt; sol = sys.solve();
 *   sol.longValue("A", 0);   // 6
 *   sol.longValue("A", 1);   // 3
 * </pre>
 */
public class LinearSystem<T> {

    /** En dessous de cette valeur absolue, un coefficient est considéré comme nul. */
    private static final double EPS = 1e-9;

    private final int rhsCount;
    private final Map<T, Integer> index = new LinkedHashMap<>();
    private final List<T> unknowns = new ArrayList<>();
    private final List<Map<Integer, Double>> rows = new ArrayList<>();
    private final List<double[]> rhs = new ArrayList<>();

    /** Système à un seul second membre. */
    public LinearSystem() {
        this(1);
    }

    /** Système à rhsCount seconds membres (ex. 2 pour résoudre x et y ensemble). */
    public LinearSystem(int rhsCount) {
        if (rhsCount < 1) throw new IllegalArgumentException("rhsCount doit être >= 1 : " + rhsCount);
        this.rhsCount = rhsCount;
    }

    // ========== CONSTRUCTION ==========

    /** Commence une équation : enchaîner plus(...) / minus(...) puis terminer par equalsTo(...). */
    public Equation equation() {
        return new Equation();
    }

    /** Ajoute directement une équation : coefficient de chaque inconnue, puis les seconds membres. */
    public void addEquation(Map<T, ? extends Number> coefficients, double... values) {
        Equation e = equation();
        coefficients.forEach((u, c) -> e.plus(u, c.doubleValue()));
        e.equalsTo(values);
    }

    /** Une équation en cours de construction (les coefficients d'une même inconnue s'additionnent). */
    public final class Equation {

        private final Map<Integer, Double> coefficients = new LinkedHashMap<>();
        private boolean done;

        private Equation() {
        }

        /** Ajoute coefficient * inconnue au membre de gauche. */
        public Equation plus(T unknown, double coefficient) {
            if (done) throw new IllegalStateException("Équation déjà terminée par equalsTo");
            coefficients.merge(indexOf(unknown), coefficient, Double::sum);
            return this;
        }

        /** Ajoute + inconnue. */
        public Equation plus(T unknown) {
            return plus(unknown, 1);
        }

        /** Ajoute - coefficient * inconnue. */
        public Equation minus(T unknown, double coefficient) {
            return plus(unknown, -coefficient);
        }

        /** Ajoute - inconnue. */
        public Equation minus(T unknown) {
            return plus(unknown, -1);
        }

        /** Termine l'équation avec ses seconds membres (autant que rhsCount) et l'ajoute au système. */
        public void equalsTo(double... values) {
            if (done) throw new IllegalStateException("Équation déjà terminée par equalsTo");
            if (values.length != rhsCount) {
                throw new IllegalArgumentException(rhsCount + " second(s) membre(s) attendu(s), reçu " + values.length);
            }
            done = true;
            rows.add(coefficients);
            rhs.add(values.clone());
        }
    }

    private int indexOf(T unknown) {
        return index.computeIfAbsent(unknown, u -> {
            unknowns.add(u);
            return unknowns.size() - 1;
        });
    }

    // ========== REQUÊTES ==========

    public int equationCount() {
        return rows.size();
    }

    public int unknownCount() {
        return unknowns.size();
    }

    /** Inconnues dans l'ordre de première apparition. */
    public List<T> unknowns() {
        return Collections.unmodifiableList(unknowns);
    }

    // ========== RÉSOLUTION ==========

    /** Résout le système par Gauss-Jordan (le système lui-même n'est pas modifié). */
    public Solution<T> solve() {
        int m = rows.size();
        int n = unknowns.size();
        double[][] a = new double[m][n];
        double[][] b = new double[m][];
        double scale = 1;
        for (int r = 0; r < m; r++) {
            for (Map.Entry<Integer, Double> e : rows.get(r).entrySet()) {
                a[r][e.getKey()] = e.getValue();
            }
            b[r] = rhs.get(r).clone();
            for (double v : b[r]) scale = Math.max(scale, Math.abs(v));
        }

        int[] pivotColumn = new int[Math.min(m, n)];
        int[] nonZero = new int[n];
        int rank = 0;
        for (int col = 0; col < n && rank < m; col++) {
            // Pivot partiel : la plus grande valeur absolue de la colonne
            int best = rank;
            for (int r = rank + 1; r < m; r++) {
                if (Math.abs(a[r][col]) > Math.abs(a[best][col])) best = r;
            }
            if (Math.abs(a[best][col]) < EPS) continue;   // colonne libre
            double[] tmp = a[best]; a[best] = a[rank]; a[rank] = tmp;
            tmp = b[best]; b[best] = b[rank]; b[rank] = tmp;

            // Normalise la ligne pivot et note ses colonnes non nulles (le système est souvent creux)
            double[] pivotRow = a[rank];
            double p = pivotRow[col];
            int count = 0;
            for (int c = col; c < n; c++) {
                if (pivotRow[c] != 0) {
                    pivotRow[c] /= p;
                    nonZero[count++] = c;
                }
            }
            pivotRow[col] = 1;
            for (int k = 0; k < rhsCount; k++) b[rank][k] /= p;

            // Élimine la colonne dans toutes les autres lignes (au-dessus et en dessous)
            for (int r = 0; r < m; r++) {
                if (r == rank) continue;
                double f = a[r][col];
                if (f == 0) continue;
                double[] row = a[r];
                for (int i = 0; i < count; i++) {
                    int c = nonZero[i];
                    double v = row[c] - f * pivotRow[c];
                    row[c] = Math.abs(v) < EPS ? 0 : v;
                }
                row[col] = 0;
                for (int k = 0; k < rhsCount; k++) b[r][k] -= f * b[rank][k];
            }
            pivotColumn[rank++] = col;
        }

        // Cohérent si les lignes sans pivot (0 = second membre) ont un second membre nul
        boolean consistent = true;
        double tolerance = 1e-6 * scale;
        for (int r = rank; r < m && consistent; r++) {
            for (int k = 0; k < rhsCount; k++) {
                if (Math.abs(b[r][k]) > tolerance) consistent = false;
            }
        }

        // Une inconnue est déterminée si sa ligne pivot ne contient aucune autre inconnue (libre)
        Map<T, double[]> values = new LinkedHashMap<>();
        for (int r = 0; r < rank; r++) {
            int col = pivotColumn[r];
            boolean alone = true;
            for (int c = 0; c < n && alone; c++) {
                if (c != col && Math.abs(a[r][c]) >= EPS) alone = false;
            }
            if (alone) values.put(unknowns.get(col), b[r].clone());
        }

        Set<T> undetermined = new LinkedHashSet<>(unknowns);
        undetermined.removeAll(values.keySet());
        return new Solution<>(consistent, rank, values, undetermined);
    }

    /**
     * Résout A.x = b pour une matrice quelconque (m lignes, n colonnes).
     * @return x (n valeurs) si la solution existe et est unique, sinon null
     */
    public static double[] solve(double[][] a, double[] b) {
        LinearSystem<Integer> sys = new LinearSystem<>();
        int n = a.length == 0 ? 0 : a[0].length;
        for (int r = 0; r < a.length; r++) {
            LinearSystem<Integer>.Equation e = sys.equation();
            for (int c = 0; c < n; c++) e.plus(c, a[r][c]);
            e.equalsTo(b[r]);
        }
        Solution<Integer> sol = sys.solve();
        if (!sol.isConsistent() || sol.determined().size() != n) return null;
        double[] x = new double[n];
        for (int c = 0; c < n; c++) x[c] = sol.value(c);
        return x;
    }

    // ========== SOLUTION ==========

    /** Résultat de solve() : cohérence, rang, et valeurs des inconnues déterminées. */
    public static final class Solution<T> {

        private final boolean consistent;
        private final int rank;
        private final Map<T, double[]> values;
        private final Set<T> undetermined;

        private Solution(boolean consistent, int rank, Map<T, double[]> values, Set<T> undetermined) {
            this.consistent = consistent;
            this.rank = rank;
            this.values = values;
            this.undetermined = undetermined;
        }

        /** Faux si les équations se contredisent (aucune solution) : les valeurs n'ont alors pas de sens. */
        public boolean isConsistent() {
            return consistent;
        }

        /** Nombre d'équations indépendantes. */
        public int rank() {
            return rank;
        }

        /** Vrai si l'inconnue a une valeur unique (les autres peuvent rester libres). */
        public boolean isDetermined(T unknown) {
            return values.containsKey(unknown);
        }

        /** Inconnues déterminées, dans l'ordre de première apparition. */
        public Set<T> determined() {
            return Collections.unmodifiableSet(values.keySet());
        }

        /** Inconnues qui dépendent d'au moins une inconnue libre. */
        public Set<T> undetermined() {
            return Collections.unmodifiableSet(undetermined);
        }

        /** Valeur de l'inconnue pour le premier second membre. */
        public double value(T unknown) {
            return value(unknown, 0);
        }

        /** Valeur de l'inconnue pour le second membre numéro rhs (à partir de 0). */
        public double value(T unknown, int rhs) {
            if (!consistent) throw new IllegalStateException("Système incohérent : aucune solution");
            double[] v = values.get(unknown);
            if (v == null) throw new IllegalStateException("Inconnue non déterminée : " + unknown);
            return v[rhs];
        }

        /** Valeur arrondie à l'entier le plus proche (pour des solutions entières calculées en double). */
        public long longValue(T unknown, int rhs) {
            return Math.round(value(unknown, rhs));
        }

        public long longValue(T unknown) {
            return longValue(unknown, 0);
        }

        @Override
        public String toString() {
            return "Solution[consistent=" + consistent + ", rank=" + rank
                + ", determined=" + values.size() + ", undetermined=" + undetermined.size() + "]";
        }
    }
}
