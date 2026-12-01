package aoc2026.days;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import aoc2026.utils.InputReader;

public class Day01 {

	public static void main(String[] args) {
		List<String> lines = InputReader.readDay(1);

		Map<Integer, Record> map = new HashMap<Integer, Record>();
		
		lines.forEach(s -> {
			int v = Integer.parseInt(s);
			Record rec = map.putIfAbsent(v, new Record(v));
			map.get(v).count++;
		});
		
		List<Record> list = new ArrayList<Day01.Record>(map.values());
		Collections.sort(list);
		Collections.reverse(list);
		
		System.out.println(list.get(0).value * list.get(1).value * list.get(2).value);
		
		Collections.reverse(list);
		
		System.out.println(list.get(0).value * list.get(1).value * list.get(2).value);
	}
	
	private static class Record implements Comparable<Record> {
		
		int value;
		int count;
		
		public Record(int v) {
			value = v;
		}

		@Override
		public int compareTo(Record o) {
			return Integer.compare(count, o.count);
		}
	}
}
