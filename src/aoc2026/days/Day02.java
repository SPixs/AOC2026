package aoc2026.days;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import aoc2026.utils.InputReader;

public class Day02 {

	private record Entry(char from, char to) {}

	public static void main(String[] args) {
		String input = InputReader.readDay(2).get(0);

		String pattern = "roygbvroygbv";

		Map<Entry, Integer> distances = new HashMap<>();
		for (int i = 0; i < pattern.length(); i++) {
			char from = pattern.charAt(i);
			for (int j = i + 1; j < pattern.length(); j++) {
				char to = pattern.charAt(j);
				distances.put(new Entry(from, to), j - i);
				if (from == to) break;
			}
		}

		int distance = 0;
		char position = 'r';
		for (char to : input.toCharArray()) {
			distance += distances.get(new Entry(position, to));
			position = to;
		}

		System.out.println(distance);

		List<Character> path = new ArrayList<>();
		for (char c : input.toCharArray()) path.add(c);

		distance = 0;
		position = 'r';
		while (!path.isEmpty()) {
			int index = 0;
			int best = 0;
			for (int i = 0; i < path.size(); i++) {
				int d = distances.get(new Entry(position, path.get(i)));
				if (d > best) {
					index = i;
					best = d;
				}
			}
			distance += best;
			position = path.remove(index);
		}

		System.out.println(distance);
	}
}
