package aoc2026.days;

import java.awt.Point;
import java.util.HashSet;
import java.util.Set;

import aoc2026.utils.InputReader;

public class Day03 {

	public static void main(String[] args) {
		char[][] grid = InputReader.parseCharGrid(InputReader.readDay(3));

		int width = grid[0].length;
		int height = grid.length;

		int count = 0;
		for (int x = 0; x < width - 1; x++) {
			for (int y = 0; y < height - 1; y++) {
				int d = Math.min(width - x, height - y);
				for (int delta = 1; delta < d; delta++) {
					if (grid[y][x] == '#' && grid[y + delta][x] == '#' && grid[y][x + delta] == '#' && grid[y + delta][x + delta] == '#') {
						count++;
					}
				}
			}
		}

		System.out.println(count);

		Set<Set<Point>> all = new HashSet<>();
		for (int x = 0; x < width - 1; x++) {
			for (int y = 0; y < height - 1; y++) {
				if (grid[y][x] == '#') {
					for (int x2 = x; x2 < width; x2++) {
						for (int y2 = y; y2 < height; y2++) {
							if ((x != x2 || y != y2) && grid[y2][x2] == '#') {
								int dx = x2 - x;
								int dy = y2 - y;
								int x3 = x2 - dy;
								int y3 = y2 + dx;
								int x4 = x - dy;
								int y4 = y + dx;
								if (x3 >= 0 && x4 >= 0 && y3 >= 0 && y4 >= 0 && x3 < width && x4 < width && y3 < height && y4 < height) {
									if (grid[y3][x3] == '#' && grid[y4][x4] == '#') {
										all.add(Set.of(new Point(x, y), new Point(x2, y2), new Point(x3, y3), new Point(x4, y4)));
									}
								}
							}
						}
					}
				}
			}
		}

		System.out.println(all.size());
	}
}
