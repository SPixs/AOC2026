package aoc2026.days;

import java.util.List;
import java.util.concurrent.TimeUnit;

import aoc2026.utils.InputReader;
import aoc2026.utils.LinearSystem;
import aoc2026.utils.LinearSystem.Solution;
import aoc2026.utils.Point2D;

/**
 * Advent of Code 2026 - Day 7
 * https://adventofcode.com/2026/day/7
 */
public class Day07 {

	public static void main(String[] args) {
        // Lecture de l'input
        List<String> lines = InputReader.readDay(7);
        
        long startTime = System.nanoTime();
        LinearSystem<String> system = new LinearSystem<String>(2);
        for (String line : lines) {
        	if (line.contains(" at ")) {
        		String name = line.substring(0, line.indexOf(" "));
        		String[] coordinates = line.substring(line.indexOf("at")+3).split(",");
        		int x = Integer.parseInt(coordinates[0]);
        		int y = Integer.parseInt(coordinates[1]);
        		system.equation().plus(name).equalsTo(x,y);
        	}
        	else if (line.contains("from")) {
        		String name = line.substring(0, line.indexOf(" "));
        		String[] coordinates = line.substring(line.indexOf("is")+3, line.indexOf(" from")).split(",");
        		String originName = line.substring(line.indexOf("from")+5);
        		int x = Integer.parseInt(coordinates[0]);
        		int y = Integer.parseInt(coordinates[1]);
        		system.equation().plus(name).minus(originName).equalsTo(x,y);
        	}
        	else if (line.contains("between")) {
        		String name = line.substring(0, line.indexOf(" "));
        		String[] points = line.substring(line.indexOf("between")+8).split("and");
        		String point1Name = points[0].trim();
        		String point2Name = points[1].trim();
        		system.equation().plus(name, 2).minus(point1Name, 2).plus(point1Name).minus(point2Name).equalsTo(0,0);
        	}
        }
        
        long createSystemTime = System.nanoTime() - startTime;
        System.out.println("System created in " + TimeUnit.NANOSECONDS.toMillis(createSystemTime) + "ms");
        startTime = System.nanoTime();

        Solution<String> solve = system.solve();
        if (!solve.isConsistent()) {
        	throw new IllegalStateException("Systeme non consistent");
        }
        long solveSystemTime = System.nanoTime() - startTime;
        System.out.println("System solved in " + TimeUnit.NANOSECONDS.toMillis(solveSystemTime) + "ms");
        
        // ===== PART 1 =====
        startTime = System.nanoTime();

        String result1 = solvePart1(solve);
        long part1Time = System.nanoTime() - startTime;
        System.out.println("Result part 1 : " + result1 + " in " +
            TimeUnit.NANOSECONDS.toMillis(part1Time) + "ms");

        // ===== PART 2 =====
        startTime = System.nanoTime();

        String result2 = solvePart2(solve);
        long part2Time = System.nanoTime() - startTime;
        System.out.println("Result part 2 : " + result2 + " in " +
            TimeUnit.NANOSECONDS.toMillis(part2Time) + "ms");
    }

    private static String solvePart1(Solution<String> solve) {
        int x = (int) solve.longValue("SHOVEL", 0);
        int y = (int) solve.longValue("SHOVEL", 1);
        return String.valueOf(new Point2D(x,y));
    }

    private static String solvePart2(Solution<String> solve) {
        int x = (int) solve.longValue("X", 0);
        int y = (int) solve.longValue("X", 1);
        return String.valueOf(new Point2D(x,y));
    }
}
