package aoc2026.days;

import aoc2026.days.Day05.Action;
import aoc2026.utils.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Advent of Code 2026 - Day 5
 * https://adventofcode.com/2026/day/5
 */
public class Day05 {

    public static abstract class Action {

		protected abstract int apply(int value);

	}
    
    private static class KeyPressedAction extends Action {
    	
    	private int value;

		public KeyPressedAction(int value) {
    		this.value = value;
    	}

		@Override
		protected int apply(int value) {
			return Integer.parseInt(""+value+""+this.value);
		}

		@Override
		public String toString() {
			return "[" + value + "]";
		}
    	
    }

    private static class MultiplyAction extends Action {
    	private int value;

		public MultiplyAction(int value) {
    		this.value = value;
    	}

		@Override
		protected int apply(int value) {
			return value*this.value;
		}

		@Override
		public String toString() {
			return "[*" + value + "]";
		}
    }

    private static class DivideAction extends Action {
    	private int value;

		public DivideAction(int value) {
    		this.value = value;
    	}
		
		@Override
		protected int apply(int value) {
			return (int)(value/this.value);
		}

		@Override
		public String toString() {
			return "[/" + value + "]";
		}
    }

    private static class ReplaceAction extends Action {
    	private int value1;
    	private int value2;

		public ReplaceAction(int value1, int value2) {
    		this.value1 = value1;
    		this.value2 = value2;
    	}

		@Override
		protected int apply(int value) {
			String v = String.valueOf(value).replaceAll(""+value1, ""+value2);
			return Integer.parseInt(v);
		}

		@Override
		public String toString() {
			return "[" + value1 + "->" + value2 + "]";
		}
    }

    private static class OctalAction extends Action {

		@Override
		protected int apply(int value) {
			return Integer.parseInt(Integer.toOctalString(value));
		}

		@Override
		public String toString() {
			return "[oct]";
		}
    }

    private static class BackscapedAction extends Action {

		@Override
		protected int apply(int value) {
			return value / 10;
		}

		@Override
		public String toString() {
			return "[bksp]";
		}
    }

    public static void main(String[] args) {

        List<String> lines = InputReader.readDay(5);
        List<String> tokens = InputReader.findAll(lines.get(0), "(?<=\\[)[^\\]]+(?=\\])");
        
        List<Action> actions = parseActions(tokens);
        
        // ===== PART 1 =====
        long startTime = System.nanoTime();

        long result1 = solvePart1(actions);
        long part1Time = System.nanoTime() - startTime;
        System.out.println("Result part 1 : " + result1 + " in " +
            TimeUnit.NANOSECONDS.toMillis(part1Time) + "ms");

        // ===== PART 2 =====
        startTime = System.nanoTime();

        long result2 = solvePart2(actions);
        long part2Time = System.nanoTime() - startTime;
        System.out.println("Result part 2 : " + result2 + " in " +
            TimeUnit.NANOSECONDS.toMillis(part2Time) + "ms");
    }

    private static List<Action> parseActions(List<String> tokens) {
		List<Action> actions = new ArrayList<Day05.Action>();
		for(String token : tokens) {
			if (token.contains("*")) {
				actions.add(new MultiplyAction(Integer.parseInt(token.substring(1))));
			}
			else if (token.contains("/")) {
				actions.add(new DivideAction(Integer.parseInt(token.substring(1))));
			}
			else if (token.contains("->")) {
				int value1 = Integer.parseInt(token.substring(0, token.indexOf("->")));
				int value2 = Integer.parseInt(token.substring(token.indexOf("->")+2));
				actions.add(new ReplaceAction(value1, value2));
			}
			else if (token.contains("bksp")) {
				actions.add(new BackscapedAction());
			}
			else if (token.contains("oct")) {
				actions.add(new OctalAction());
			}
			else {
				actions.add(new KeyPressedAction(Integer.parseInt(token)));
			}
		}
		return actions;
	}

	private static long solvePart1(List<Action> actions) {
        Set<Integer> results = new HashSet<Integer>();
        recurse(0, actions, results, 0, "0");
        return results.stream().mapToInt(i -> i.intValue()).reduce((a, b) -> { return a + b; }).orElseThrow();
    }

    private static void recurse(int value, List<Action> actions, Set<Integer> results, int pressCounter, String trace) {
    	
    	if (pressCounter > 1) {
    		results.add(value);
//			System.out.println(trace);
    	}
    	
		if (pressCounter == 3) {
			return;
		}
		
		for (Action action : actions) {
			int newValue = action.apply(value);
			recurse(newValue, actions, results, pressCounter+1, trace + " " + action + " " + newValue);
		}
	}

	private static long solvePart2(List<Action> actions) {
		Set<Integer> results = new HashSet<Integer>();
		bfs(0, actions, results);
        return results.stream().mapToInt(i -> i.intValue()).reduce((a, b) -> { return a + b; }).orElseThrow();
    }

	
	private static void bfs(int value, List<Action> actions, Set<Integer> results) {
		Set<Integer> candidates = new HashSet<Integer>();
		candidates.add(0);
		
		while (!candidates.isEmpty()) {
			Set<Integer> nextCandidates = new HashSet<Integer>();
			for (int c : candidates) {
				for (Action action : actions) {
					int newC = action.apply(c);
					if (newC < 10000) {
						if (!results.contains(newC)) {
							results.add(newC);
							nextCandidates.add(newC);
						}
					}
				}
			}
			candidates = nextCandidates;
		}
	}
}