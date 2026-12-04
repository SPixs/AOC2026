package aoc2026.days;

import aoc2026.utils.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Advent of Code 2026 - Day 4
 * https://adventofcode.com/2026/day/4
 */
public class Day04 {

    public static void main(String[] args) {

        List<String> lines = InputReader.readDay(4);

        long startTime = System.nanoTime();

        long result1 = solvePart1(lines);
        long part1Time = System.nanoTime() - startTime;
        System.out.println("Result part 1 : " + result1 + " in " +
            TimeUnit.NANOSECONDS.toMillis(part1Time) + "ms");

        startTime = System.nanoTime();

        long result2 = solvePart2(lines);
        long part2Time = System.nanoTime() - startTime;
        System.out.println("Result part 2 : " + result2 + " in " +
            TimeUnit.NANOSECONDS.toMillis(part2Time) + "ms");
    	
//    	System.out.println(getPattern("??b?????"));
    }

    private static long solvePart1(List<String> lines) {
    	
    	long result = lines.stream().mapToLong(s -> patternSearch(s)).sum();
    	
        return result;
    }

	private static long solvePart2(List<String> lines) {
        String barCode = "";
        for (String s : lines) {
        	barCode += s;
        }
        
        return patternSearch(barCode);
    }
	
	private static int patternSearch(String barCode) {
		for (int l=1;l<=barCode.length();l++) {
			if (l==16) {
				Thread.yield();
			}
			List<Set<Character>> allPossibleValues = new ArrayList<Set<Character>>();
			for (int i=0;i<l;i++) {
				Set<Character> possibleValues = new HashSet<Character>();
				int p = i;
				while (p<barCode.length()) {
					possibleValues.add(barCode.charAt(p));
					p+=l;
				}
				allPossibleValues.add(possibleValues);
			}
			boolean found = true;
			for (Set<Character> s : allPossibleValues) {
				if ((!s.contains('?') && s.size() > 1) || (s.contains('?') && s.size() > 2)) {
					found = false;
				}
			}
			if (found) {
				return l;
			}
		}
		throw new IllegalStateException();
	}
}
