package aoc2026.days;

import aoc2026.days.Day11.Operation;
import aoc2026.days.Day11.SimpleOperation;
import aoc2026.utils.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Advent of Code 2026 - Day 11
 * https://adventofcode.com/2026/day/11
 */
public class Day11 {

	public static abstract class Operation {
		
		public abstract long apply(long acc);

		protected abstract Set<Long> reverse(Set<Long> values);

		protected abstract List<Range> reverse(List<Range> allRanges);
	}

    public static class SimpleOperation extends Operation {

		private ALUOperation aluOperation;

		public SimpleOperation(ALUOperation aluOperation) {
			this.aluOperation = aluOperation;
		}

		public long apply(long acc) {
			return aluOperation.apply(acc);
		}

		@Override
		public Set<Long> reverse(Set<Long> ranges) {
			return ranges.stream().map(v -> aluOperation.reverse(v)).collect(Collectors.toSet());
		}

		@Override
		protected List<Range> reverse(List<Range> allRanges) {
			return allRanges.stream().map(r -> aluOperation.reverse(r)).collect(Collectors.toList());
		}
	}

    public static class TestOperation extends Operation {

		private ALUOperation aluOperation;
		private char comparator;
		private long value;

		public TestOperation(ALUOperation aluOperation, char comparator, long value) {
			this.aluOperation = aluOperation;
			this.comparator = comparator;
			this.value = value;
		}

		public long apply(long acc) {
			if (comparator == '<' && acc < value) {
				return aluOperation.apply(acc);
			}
			if (comparator == '>' && acc > value) {
				return aluOperation.apply(acc);
			}
			return acc;
		}

		@Override
		public Set<Long> reverse(Set<Long> ranges) {
			HashSet<Long> result = new HashSet<Long>();
			for (long v : ranges) {
		        long candidate = aluOperation.reverse(v);

		        // Branche conditionnelle
		        if (comparator == '<' && candidate < value) {
		            result.add(candidate);
		        }
		        if (comparator == '>' && candidate > value) {
		            result.add(candidate);
		        }

		        // Branche else : acc reste inchangé
		        if (comparator == '<' && v >= value) {
		            result.add(v);
		        }
		        if (comparator == '>' && v <= value) {
		            result.add(v);
		        }
		    }
			return result;
		}

		@Override
		protected List<Range> reverse(List<Range> allRanges) {
			List<Range> result = new ArrayList<Range>();
			for (Range r : allRanges) {
				Range candidate = aluOperation.reverse(r); 

		        if (comparator == '<' && candidate.atMost(value-1).isPresent()) {
		        	result.add(candidate.atMost(value-1).get());
		        }
		        if (comparator == '<' && r.atLeast(value).isPresent()) {
		        	result.add(r.atLeast(value).get());
		        }
		        if (comparator == '>' && candidate.atLeast(value+1).isPresent()) {
		        	result.add(candidate.atLeast(value+1).get());
		        }
		        if (comparator == '>' && r.atMost(value).isPresent()) {
		        	result.add(r.atMost(value).get());
		        }
		    }
			return result;
		}
	}
    
    private static class ALUOperation {
    	
    	public boolean isAdd = true;
    	public long value = 0l;
    	
    	public ALUOperation(String txt) {
    		String[] split = txt.split(" ");
    		if (split[0].equals("acc") && split[1].equals("+")) {
    			isAdd = true;
    			value = Long.parseLong(split[2]);
    		}
    		else if (split[2].equals("acc") && split[1].equals("-")) {
    			isAdd = false;
    			value = Long.parseLong(split[0]);
    		}
    		else throw new IllegalStateException();
    	}
    	
    	public long reverse(long acc) {
    		if (isAdd) return acc - value;
    		else return value - acc;
    	}

    	public Range reverse(Range r) {
    		if (isAdd) {
				return r.shift(-value);
			}
			else {
				return new Range(value-r.end(), value-r.start());
			}
    	}
    	
		public long apply(long acc) {
    		if (isAdd) return acc + value;
    		else return value - acc;
    	}
		
		public long getValue() { return value; }
	}

	public static void main(String[] args) {
        // Lecture de l'input
        List<String> lines = InputReader.readDay(11);
        // String content = InputReader.readAll("input/input_day11.txt");

        // ===== PART 1 =====
        long startTime = System.nanoTime();

        long result1 = solvePart1(lines);

        long part1Time = System.nanoTime() - startTime;
        System.out.println("Result part 1 : " + result1 + " in " +
            TimeUnit.NANOSECONDS.toMillis(part1Time) + "ms");

        // ===== PART 2 =====
        startTime = System.nanoTime();

        long result2 = solvePart2(lines);

        long part2Time = System.nanoTime() - startTime;
        System.out.println("Result part 2 : " + result2 + " in " +
            TimeUnit.NANOSECONDS.toMillis(part2Time) + "ms");
    }

    private static long solvePart1(List<String> lines) {
    	List<Operation> operations = new ArrayList<Day11.Operation>();
        for (String line : lines) {
        	String rhs = line.split("=")[1].trim();
			if (rhs.contains("<")) {
				String operation = rhs.substring(0, rhs.indexOf("if")).trim();
				long value = Long.parseLong(rhs.substring(rhs.indexOf("<")+1).trim());
				Operation action = new TestOperation(new ALUOperation(operation), '<', value);
				operations.add(action);
			}
			else if (rhs.contains(">")) {
				String operation = rhs.substring(0, rhs.indexOf("if")).trim();
				long value = Long.parseLong(rhs.substring(rhs.indexOf(">")+1).trim());
				Operation action = new TestOperation(new ALUOperation(operation), '>', value);
				operations.add(action);
			}
			else {
				Operation action = new SimpleOperation(new ALUOperation(rhs.trim()));
				operations.add(action);
			}
		}
        
        long acc = 2026;
        for (Operation operation : operations) {
			acc = operation.apply(acc);
		}
        
        return acc;
    }

	private static long solvePart2(List<String> lines) {
		List<Operation> operations = new ArrayList<Day11.Operation>();
        for (String line : lines) {
        	String rhs = line.split("=")[1].trim();
			if (rhs.contains("<")) {
				String operation = rhs.substring(0, rhs.indexOf("if")).trim();
				long value = Long.parseLong(rhs.substring(rhs.indexOf("<")+1).trim());
				Operation action = new TestOperation(new ALUOperation(operation), '<', value);
				operations.add(action);
			}
			else if (rhs.contains(">")) {
				String operation = rhs.substring(0, rhs.indexOf("if")).trim();
				long value = Long.parseLong(rhs.substring(rhs.indexOf(">")+1).trim());
				Operation action = new TestOperation(new ALUOperation(operation), '>', value);
				operations.add(action);
			}
			else {
				Operation action = new SimpleOperation(new ALUOperation(rhs.trim()));
				operations.add(action);
			}
		}
        
//        Collections.reverse(operations);
//        Set<Long> values = Collections.singleton(2026l);
//        for (Operation operation : operations) {
//        	values = operation.reverse(values);
//        	System.out.println(values.size());
//		}
//        System.out.println(values);
//        System.out.println(values.size());
        
        Collections.reverse(operations);
        Range range = Range.ofLength(2026, 1);
        List<Range> allRanges = Collections.singletonList(range);
        for (Operation operation : operations) {
        	allRanges = operation.reverse(allRanges);
        	allRanges = Range.merge(allRanges);
 		}

        long result = allRanges.stream().mapToLong(r -> r.length()).sum();
        return result;
    }
}
