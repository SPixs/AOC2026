package aoc2026.days;

import aoc2026.days.Day09.Tile;
import aoc2026.utils.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import javax.print.attribute.HashAttributeSet;

/**
 * Advent of Code 2026 - Day 9
 * https://adventofcode.com/2026/day/9
 */
public class Day09 {

    public static class Tile {

		private int x;
		private int y;
		private char c;
		private Grid<Character> grid;

		public Tile(int x, int y, Grid<Character> g) {
			this.x = x;
			this.y = y;
			this.c = g.get(x, y);
			this.grid = g;
		}
		
		public boolean isObstruction() { 
			return c == '#';
		}
		
		public boolean isDamaged() { 
			return c == '.';
		}
		
		public boolean connectLeft() {
			return c == '-' || c == '7' || c == 'J';
		}

		public boolean connectRight() {
			return c == '-' || c == 'L' || c == 'F';
		}

		public boolean connectUp() {
			return c == '|' || c == 'L' || c == 'J';
		}

		public boolean connectDown() {
			return c == '|' || c == '7' || c == 'F';
		}
		
		public Tile getLeftTile(Grid<Tile> grid) {
			if (x <= 0) return null;
			return grid.get(x-1, y);
		}

		public Tile getRightTile(Grid<Tile> grid) {
			if (x >= grid.width-1) return null;
			return grid.get(x+1, y);
		}

		public Tile getUpTile(Grid<Tile> grid) {
			if (y <= 0) return null;
			return grid.get(x, y-1);
		}

		public Tile getDownTile(Grid<Tile> grid) {
			if (y >= grid.height-1) return null;
			return grid.get(x, y+1);
		}
		
		@Override
			public String toString() {
				return String.valueOf(c);
			}

		public void setChar(char c) {
			this.c = c;
		}
		
		public int getMicroseconds() {
			int result = 0;
			if (c == '|') result = 2;
			if (c == '-') result = 3;
			if (c == 'F') result = 5;
			if (c == '7') result = 7;
			if (c == 'L') result = 11;
			if (c == 'J') result = 13;
			int coefficient = 1+y+x*1000;
			return result * coefficient;
		}
    }

	public static void main(String[] args) {
        // Lecture de l'input
        List<String> lines = InputReader.readDay(9);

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
        Grid<Character> rawGrid = parse(lines);
        System.out.println("Grille " + rawGrid.width + " x " + rawGrid.height);
        
        Grid<Tile> grid = computeInitalGrid(rawGrid);
        long time = grid.allPoints().mapToLong(p -> grid.get(p).getMicroseconds()).sum();
        
        return time;
    }

	private static Grid<Tile> computeInitalGrid(Grid<Character> rawGrid) {
		Grid<Tile> grid = new Grid<Day09.Tile>(rawGrid.width, rawGrid.height);
        for (int y=0;y<rawGrid.height;y++) {
            for (int x=0;x<rawGrid.width;x++) {
            	char c = rawGrid.get(x, y);
            	Tile t = new Tile(x, y, rawGrid);
            	grid.set(x, y, t);
            }
        }
        
        boolean hasChanged = true;
        while (hasChanged) {
        	hasChanged = false;
        	for (int y=0;y<grid.height;y++) {
                for (int x=0;x<grid.width;x++) {
                	Tile tile = grid.get(x, y);
                	
                	if (tile.isDamaged()) {
	                	// count closed connections
	                	Set<Tile> closedConnectedTile = new HashSet<Day09.Tile>();
	                	Set<Tile> openedConnectedTile = new HashSet<Day09.Tile>();
	                	Tile upTile = tile.getUpTile(grid);
	                	if (upTile != null && upTile.connectDown()) { closedConnectedTile.add(upTile); }
	                	Tile downTile = tile.getDownTile(grid);
	                	if (downTile != null && downTile.connectUp()) { closedConnectedTile.add(downTile); }
	                	Tile leftTile = tile.getLeftTile(grid);
	                	if (leftTile != null && leftTile.connectRight()) { closedConnectedTile.add(leftTile); }
	                	Tile rightTile = tile.getRightTile(grid);
	                	if (rightTile != null && rightTile.connectLeft()) { closedConnectedTile.add(rightTile); }
	                	
	                	// count closed connections
	                	if (upTile != null && upTile.isDamaged()) { openedConnectedTile.add(upTile); }
	                	if (downTile != null && downTile.isDamaged()) { openedConnectedTile.add(downTile); }
	                	if (leftTile != null && leftTile.isDamaged()) { openedConnectedTile.add(leftTile); }
	                	if (rightTile != null && rightTile.isDamaged()) { openedConnectedTile.add(rightTile); }

	                	HashSet<Tile> candidates = new HashSet<Tile>();
	                	if (closedConnectedTile.size() == 2) {
	                		candidates.addAll(closedConnectedTile);
	                	}
	                	else if (closedConnectedTile.size() + openedConnectedTile.size() == 2) {
	                		candidates.addAll(openedConnectedTile);
		                	candidates.addAll(closedConnectedTile);	
	                	}
	                	
	                	if (candidates.size() == 2) {
	                		hasChanged = true;
	                		if (candidates.contains(leftTile) && candidates.contains(rightTile)) { tile.setChar('-'); }
	                		if (candidates.contains(upTile) && candidates.contains(downTile)) { tile.setChar('|'); }
	                		if (candidates.contains(leftTile) && candidates.contains(upTile)) { tile.setChar('J'); }
	                		if (candidates.contains(leftTile) && candidates.contains(downTile)) { tile.setChar('7'); }
	                		if (candidates.contains(rightTile) && candidates.contains(upTile)) { tile.setChar('L'); }
	                		if (candidates.contains(rightTile) && candidates.contains(downTile)) { tile.setChar('F'); }
	                	}
                	}
                }
            }
        }
		return grid;
	}

    private static long solvePart2(List<String> lines) {
    	Grid<Character> rawGrid = parse(lines);
        System.out.println("Grille " + rawGrid.width + " x " + rawGrid.height);
        
        Grid<Tile> grid = computeInitalGrid(rawGrid);
        List<Tile> damagedTiles = grid.allPoints().map(p -> grid.get(p)).filter(t -> t.isDamaged()).collect(Collectors.toList());
        for (Tile tile : damagedTiles) {
        	Set<Tile> closedConnectedTile = new HashSet<Day09.Tile>();
        	Set<Tile> openedConnectedTile = new HashSet<Day09.Tile>();
        	Tile upTile = tile.getUpTile(grid);
        	if (upTile != null && upTile.connectDown()) { closedConnectedTile.add(upTile); }
        	Tile downTile = tile.getDownTile(grid);
        	if (downTile != null && downTile.connectUp()) { closedConnectedTile.add(downTile); }
        	Tile leftTile = tile.getLeftTile(grid);
        	if (leftTile != null && leftTile.connectRight()) { closedConnectedTile.add(leftTile); }
        	Tile rightTile = tile.getRightTile(grid);
        	if (rightTile != null && rightTile.connectLeft()) { closedConnectedTile.add(rightTile); }
        	
        	// count closed connections
        	if (upTile != null && upTile.isDamaged()) { openedConnectedTile.add(upTile); }
        	if (downTile != null && downTile.isDamaged()) { openedConnectedTile.add(downTile); }
        	if (leftTile != null && leftTile.isDamaged()) { openedConnectedTile.add(leftTile); }
        	if (rightTile != null && rightTile.isDamaged()) { openedConnectedTile.add(rightTile); }

        	HashSet<Tile> candidates = new HashSet<Tile>();
    		candidates.addAll(openedConnectedTile);
        	candidates.addAll(closedConnectedTile);	
		}
        
        int traceCount = (int) grid.allPoints().filter(p -> !grid.get(p).isObstruction()).count();
        
        long recurse = recurse(grid, damagedTiles, traceCount);
        return recurse;
    }
    
    private static long recurse(Grid<Tile> grid, List<Tile> damagedTiles, int traceCount) {
    	
    	
    	if (damagedTiles.isEmpty()) {
            // tout est rempli sans petite boucle
            return grid.allPoints().mapToLong(p -> grid.get(p).getMicroseconds()).sum();
        }

    	damagedTiles = new ArrayList<Day09.Tile>(damagedTiles);
		Tile tile= damagedTiles.remove(0);
		
		Tile upTile = tile.getUpTile(grid);
		Tile downTile = tile.getDownTile(grid);
		Tile leftTile = tile.getLeftTile(grid);
		Tile rightTile = tile.getRightTile(grid);
		
		Set<Tile> closedConnectedTile = new HashSet<Day09.Tile>();
    	Set<Tile> openedConnectedTile = new HashSet<Day09.Tile>();
    	if (upTile != null && upTile.connectDown()) { closedConnectedTile.add(upTile); }
    	if (downTile != null && downTile.connectUp()) { closedConnectedTile.add(downTile); }
    	if (leftTile != null && leftTile.connectRight()) { closedConnectedTile.add(leftTile); }
    	if (rightTile != null && rightTile.connectLeft()) { closedConnectedTile.add(rightTile); }
    	
    	// count closed connections
    	if (upTile != null && upTile.isDamaged()) { openedConnectedTile.add(upTile); }
    	if (downTile != null && downTile.isDamaged()) { openedConnectedTile.add(downTile); }
    	if (leftTile != null && leftTile.isDamaged()) { openedConnectedTile.add(leftTile); }
    	if (rightTile != null && rightTile.isDamaged()) { openedConnectedTile.add(rightTile); }

    	if (closedConnectedTile.size() > 2) return -1;
    	
    	HashSet<Tile> candidates = new HashSet<Tile>();
    	if (closedConnectedTile.size() == 2) {
    		candidates.addAll(closedConnectedTile);
    	}
    	else {
    		candidates.addAll(openedConnectedTile);
        	candidates.addAll(closedConnectedTile);	
    	}
    	
    	long result = -1;
    	if (candidates.contains(leftTile) && candidates.contains(rightTile) && !closedConnectedTile.contains(upTile) && !closedConnectedTile.contains(downTile)) { 
    		tile.setChar('-'); 
    		if (!closesSmallLoop(grid, tile, traceCount)) {
    	        result = recurse(grid, damagedTiles, traceCount);
    	        if (result >= 0) return result;   
    	    }
    	}
		if (candidates.contains(upTile) && candidates.contains(downTile) && !closedConnectedTile.contains(leftTile) && !closedConnectedTile.contains(rightTile)) { 
			tile.setChar('|'); 
			if (!closesSmallLoop(grid, tile, traceCount)) {
		        result = recurse(grid, damagedTiles, traceCount);
		        if (result >= 0) return result;   
		    }
		}
		if (candidates.contains(leftTile) && candidates.contains(upTile)  && !closedConnectedTile.contains(rightTile) && !closedConnectedTile.contains(downTile))  { 
			tile.setChar('J'); 
			if (!closesSmallLoop(grid, tile, traceCount)) {
		        result = recurse(grid, damagedTiles, traceCount);
		        if (result >= 0) return result;   
		    }
		}
		if (candidates.contains(leftTile) && candidates.contains(downTile) && !closedConnectedTile.contains(upTile) && !closedConnectedTile.contains(rightTile)) { 
			tile.setChar('7'); 
			if (!closesSmallLoop(grid, tile, traceCount)) {
		        result = recurse(grid, damagedTiles, traceCount);
		        if (result >= 0) return result;  
		    }
		}
		if (candidates.contains(rightTile) && candidates.contains(upTile) && !closedConnectedTile.contains(leftTile) && !closedConnectedTile.contains(downTile)) { 
			tile.setChar('L'); 
			if (!closesSmallLoop(grid, tile, traceCount)) {
		        result = recurse(grid, damagedTiles, traceCount);
		        if (result >= 0) return result;   
		    }
		}
		if (candidates.contains(rightTile) && candidates.contains(downTile) && !closedConnectedTile.contains(upTile) && !closedConnectedTile.contains(leftTile)) { 
			tile.setChar('F'); 
			if (!closesSmallLoop(grid, tile, traceCount)) {
		        result = recurse(grid, damagedTiles, traceCount);
		        if (result >= 0) return result;  
		    }
		}
		tile.setChar('.');
		
		return result;
	}
    
	// ===== HELPER METHODS =====

    private static Grid<Character> parse(List<String> lines) {
        List<String> rows = lines.stream().filter(line -> !line.isBlank()).toList();
        return Grid.fromLines(rows);
    }
    
    private static boolean closesSmallLoop(Grid<Tile> grid, Tile start, int traceCount) {
        Tile previous = null;
        Tile current = start;
        int length = 0;
        do {
            Tile next = nextTile(grid, current, previous);
            if (next == null || next.isDamaged()) return false;   // le chemin est encore ouvert
            previous = current;
            current = next;
            length++;
        } while (current != start && length <= traceCount);
        return length < traceCount;
    }

    private static Tile nextTile(Grid<Tile> grid, Tile current, Tile previous) {
        if (current.connectUp() && current.getUpTile(grid) != previous) return current.getUpTile(grid);
        if (current.connectDown() && current.getDownTile(grid) != previous) return current.getDownTile(grid);
        if (current.connectLeft() && current.getLeftTile(grid) != previous) return current.getLeftTile(grid);
        if (current.connectRight() && current.getRightTile(grid) != previous) return current.getRightTile(grid);
        return null;
    }
}
