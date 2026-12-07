package aoc2026.days;

import aoc2026.utils.*;
import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Advent of Code 2026 - Day 6
 * https://adventofcode.com/2026/day/6
 */
public class Day06 {

    public static void main(String[] args) {
        // Lecture de l'input
        List<String> lines = InputReader.readDay(6);
        // String content = InputReader.readAll("input/input_day06.txt");

        // ===== PART 1 =====
        long startTime = System.nanoTime();

        long result1 = solvePart1(lines);

        long part1Time = System.nanoTime() - startTime;
        System.out.println("Result part 1 : " + result1 + " in " +
            TimeUnit.NANOSECONDS.toMillis(part1Time) + "ms");

        // ===== PART 2 =====
        startTime = System.nanoTime();

        String result2 = solvePart2(lines, (int) result1).toString();

        long part2Time = System.nanoTime() - startTime;
        System.out.println("Result part 2 : " + result2 + " in " +
            TimeUnit.NANOSECONDS.toMillis(part2Time) + "ms");
    }

    private static long solvePart1(List<String> lines) {
        UndirectedGraph<Integer> graph = parse(lines);
        
        List<Integer> corners = graph.nodesWithDegree(2);
        if (corners.size() != 4) 
        	throw new IllegalStateException();
        
        Map<Integer, Integer> distancesFrom = graph.distancesFrom(corners.get(0));
        
        double width = distancesFrom.values().stream().mapToInt(Integer::intValue).max().orElseThrow()/2;
        Set<Integer> middle0 = distancesFrom.entrySet().stream()
                .filter(e -> e.getValue() == width)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
        Set<Integer> middle1 = graph.distancesFrom(corners.get(1)).entrySet().stream()
                .filter(e -> e.getValue() == width)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
        Set<Integer> middle2 = graph.distancesFrom(corners.get(2)).entrySet().stream()
                .filter(e -> e.getValue() == width)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
        Set<Integer> middle3 = graph.distancesFrom(corners.get(3)).entrySet().stream()
                .filter(e -> e.getValue() == width)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
        
        middle0.retainAll(middle1);
        middle0.retainAll(middle2);
        middle0.retainAll(middle3);
        
        if (middle0.size() != 1) {
        	throw new IllegalStateException();
        }
        
        return middle0.iterator().next();
    }

//    private static long solvePart2(List<String> lines, int center) {
//        final UndirectedGraph<Integer> graph = parse(lines);
//        
//        
//        int d1 = 47 + 30;
//        Map<Integer, Integer> distancesFrom1 = graph.distancesFrom(1);
//        Set<Entry<Integer, Integer>> e = distancesFrom1.entrySet().stream().filter(en -> en.getValue() == d1).collect(Collectors.toSet());
//        return 0;
//    }

    private static Point2D solvePart2(List<String> lines, int center) {
        UndirectedGraph<Integer> graph = parse(lines);
        List<Integer> corners = graph.nodesWithDegree(2);
        int width = graph.eccentricity(corners.get(0)) / 2;   // 40

        int a = corners.get(0);
        Map<Integer, Integer> dA = graph.distancesFrom(a);
        int b = corners.stream().filter(c -> dA.get(c) == width).findFirst().orElseThrow();
        Map<Integer, Integer> dB = graph.distancesFrom(b);

        Point2D p1 = local(dA, dB, width, 1); // p1 dans le rep local
        Point2D u = local(dA, dB, width, 2).subtract(p1);      // 1->2 dans le rep local
        Point2D v = local(dA, dB, width, 3).subtract(p1);      // 1->3 dans le rep local
        Point2D w = local(dA, dB, width, 2026).subtract(p1);   // 1->2026 dans le rep local
        Point2D U = new Point2D(29 - 47, 59 - 30);             // 1->2 dans l'énoncé
        Point2D V = new Point2D(56 - 47, 35 - 30);             // 1->3 dans l'énoncé

        // Matrice M telle que M.u = U et M.v = V 
        long[] row1 = MathUtils.solveLinear2x2(u.x, u.y, U.x, v.x, v.y, V.x);
        long[] row2 = MathUtils.solveLinear2x2(u.x, u.y, U.y, v.x, v.y, V.y);

        long x = 47+row1[0]*w.x + row1[1]*w.y;
        long y = 30+row2[0]*w.x + row2[1]*w.y;
        return new Point2D((int) x, (int) y);
    }

    private static Point2D local(Map<Integer, Integer> dA, Map<Integer, Integer> dB, int width, int n) {
        int x = (dA.get(n) - dB.get(n) + width) / 2;
        return new Point2D(x, dA.get(n) - x);
    }
    

    private static UndirectedGraph<Integer> parse(List<String> lines) {
        UndirectedGraph<Integer> graph = new UndirectedGraph<>();
        for (String line : lines) {
            if (line.isBlank()) continue;
            InputReader.match(line.trim(), "(\\d+)-([\\d,]+)").ifPresentOrElse(groups -> {
                int light = Integer.parseInt(groups.get(0));
                graph.addEdges(light, InputReader.parseInts(groups.get(1), ","));
            }, () -> {
                throw new IllegalArgumentException("Ligne inattendue : " + line);
            });
        }
        return graph;
    }
}
