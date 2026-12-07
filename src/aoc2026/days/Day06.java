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

        Point2D p1 = local(dA, dB, width, 1);
        Point2D p2 = local(dA, dB, width, 2);
        Point2D p3 = local(dA, dB, width, 3);
        Point2D q = local(dA, dB, width, 2026);

        // Cramer
        Point2D u = p2.subtract(p1), v = p3.subtract(p1), w = q.subtract(p1);
        double det = u.x*v.y-u.y*v.x;
        double s = (w.x*v.y-w.y*v.x)/det;
        double t = (u.x*w.y-u.y*w.x)/det;

        double x = 47+s*(29-47)+t*(56-47);
        double y = 30+s*(59-30)+t*(35-30);
        return new Point2D((int)x, (int)y);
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
