package aoc2026.days;

import aoc2026.utils.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Advent of Code 2026 - Day 8
 * https://adventofcode.com/2026/day/8
 *
 * La chaîne part de la graine (longueur L), puis l'étape k (k = 1, 2, ...) ajoute un bloc de k caractères :
 * l'inverse des caractères [k-1 .. 2k-2]. Le bloc k commence donc à L + T(k-1), avec T(m) = m(m+1)/2,
 * et son j-ième caractère est une copie du caractère 2k-2-j : on remonte de copie en copie jusqu'à la graine.
 */
public class Day08 {

    private static final long PART2_OFFSET = 100_000_000_000_000L;

    public static void main(String[] args) {
        List<String> lines = InputReader.readDay(8);
        Input input = parse(lines);

        // ===== PART 1 =====
        long startTime = System.nanoTime();

        String result1 = password(input.seed(), input.passwordStart(), input.passwordLength());

        long part1Time = System.nanoTime() - startTime;
        System.out.println("Result part 1 : " + result1 + " in " +
            TimeUnit.NANOSECONDS.toMillis(part1Time) + "ms");

        // ===== PART 2 =====
        startTime = System.nanoTime();

        String result2 = password(input.seed(), input.passwordStart() + PART2_OFFSET, input.passwordLength());

        long part2Time = System.nanoTime() - startTime;
        System.out.println("Result part 2 : " + result2 + " in " +
            TimeUnit.NANOSECONDS.toMillis(part2Time) + "ms");
    }

    /** 
     * Les length caractères a partir de la position start (a partir de 1).
     */
    private static String password(String seed, long start, int length) {
        StringBuilder sb = new StringBuilder(length);
        for (long pos = start - 1; pos < start - 1 + length; pos++) {
            sb.append(charAt(seed, pos));
        }
        return sb.toString();
    }

    /** 
     * Caractère à la position pos (a partir de 0) de la chaine infinie. 
     */
    private static char charAt(String seed, long pos) {
        while (pos >= seed.length()) {
            long p = pos - seed.length();     // position dans la partie générée
            long k = blockOf(p);              // bloc qui contient p
            long j = p - triangle(k - 1);     // position dans le bloc
            pos = 2 * k - 2 - j;              // le caractère est une copie de celui à position 'pos'
        }
        return seed.charAt((int) pos);
    }

    /** 
     * Index k du bloc qui contient p : T(k-1) <= p < T(k). 
     **/
    private static long blockOf(long p) {
        long m = (long) ((Math.sqrt(8.0 * p + 1) - 1) / 2);   // approximation en double...
        while (triangle(m) > p) m--;                          // ... corrigée en entiers
        while (triangle(m + 1) <= p) m++;
        return m + 1;
    }

    /** Nombre triangulaire T(m) = 1 + 2 + ... + m. */
    private static long triangle(long m) {
        return m * (m + 1) / 2;
    }

    // ===== HELPER METHODS =====

    record Input(String seed, long passwordStart, int passwordLength) {
    }

    private static Input parse(List<String> lines) {
        Map<String, String> fields = new HashMap<>();
        for (String line : lines) {
            if (line.isBlank()) continue;
            int colon = line.indexOf(':');
            fields.put(line.substring(0, colon).trim(), line.substring(colon + 1).trim());
        }
        return new Input(
            fields.get("Seed"),
            Long.parseLong(fields.get("Password start")),
            Integer.parseInt(fields.get("Password length")));
    }
}
