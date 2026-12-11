package aoc2026.days;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.ToIntFunction;

import aoc2026.utils.Grid;
import aoc2026.utils.InputReader;
import aoc2026.utils.Point2D;
import aoc2026.utils.UndirectedGraph;

/**
 * Advent of Code 2026 - Day 10
 * https://adventofcode.com/2026/day/10
 */
public class Day10 {

    public static void main(String[] args) {
        // Lecture de l'input
        List<String> lines = InputReader.readDay(10);
        // String content = InputReader.readAll("input/input_day10.txt");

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
        List<Region> regions = parse(lines);
//        printRegions(regions);
        
        long result = 1;
        for (Region region : regions) {
        	List<Point2D> robots = region.robots;
        	List<Point2D> shelters = region.shelters;
        	UndirectedGraph<Point2D> graph = region.graph;
        	long totalInstructionsCount = 0;
        	for (Point2D robot : robots) {
        		Map<Point2D, Integer> distancesFrom = graph.distancesFrom(robot);
        		int distance = shelters.stream().mapToInt(s -> distancesFrom.getOrDefault(s, Integer.MAX_VALUE)).min().orElseThrow();
        		totalInstructionsCount += distance;
        	}
        	result *= totalInstructionsCount;
        }
        
        return result;
    }
    
    private static int broadcastBfs(Region region) {
        // distance de chaque case à l'abri de sa zone (les zones sont disjointes)
        Map<Point2D, Integer> toShelter = new HashMap<>();
        for (Point2D s : region.shelters()) toShelter.putAll(region.graph().distancesFrom(s));
        ToIntFunction<List<Point2D>> h = state -> state.stream().mapToInt(toShelter::get).max().orElse(0);

        record Entry(List<Point2D> state, int d, int f) {}
        Point2D[] moves = { new Point2D(0, -1), new Point2D(0, 1), new Point2D(-1, 0), new Point2D(1, 0) };
        Map<List<Point2D>, Integer> dist = new HashMap<>();
        PriorityQueue<Entry> open = new PriorityQueue<>(Comparator.comparingInt(Entry::f));
        List<Point2D> start = region.robots();
        dist.put(start, 0);
        open.add(new Entry(start, 0, h.applyAsInt(start)));
        while (!open.isEmpty()) {
            Entry e = open.poll();
            if (e.d() > dist.get(e.state())) continue;           // entrée périmée
            if (e.f() == e.d()) return e.d();                    // h = 0 : tout le monde à l'abri
            for (Point2D m : moves) {
                List<Point2D> next = new ArrayList<>();
                for (Point2D r : e.state()) {
                    Point2D target = r.add(m);
                    next.add(region.graph().contains(target) ? target : r);   // mur : il reste sur place
                }
                int nd = e.d() + 1;
                if (nd < dist.getOrDefault(next, Integer.MAX_VALUE)) {
                    dist.put(next, nd);
                    open.add(new Entry(next, nd, nd + h.applyAsInt(next)));
                }
            }
        }
        throw new IllegalStateException("aucune solution");
    }

    private static long solvePart2(List<String> lines) {
    	List<Region> regions = parse(lines);
    	
    	return regions.stream().mapToLong(r -> broadcastBfs(r)).reduce(1, (a,b) -> a*b);
    }

    // ===== HELPER METHODS =====

    /** Une région : sa grille, le graphe de ses cases praticables, ses robots (@) et ses abris (S). */
    record Region(Grid<Character> grid, UndirectedGraph<Point2D> graph, List<Point2D> robots, List<Point2D> shelters) {}

    /** Les régions sont séparées par des lignes vides. */
    private static List<Region> parse(List<String> lines) {
        List<Region> regions = new ArrayList<>();
        for (List<String> block : InputReader.splitByEmptyLines(lines)) {
            regions.add(parseRegion(Grid.fromLines(block)));
        }
        return regions;
    }

    /**
     * Un nœud par case praticable (., @, S), identifié par sa position ;
     * une arête entre deux cases praticables voisines (haut, bas, gauche, droite).
     */
    private static Region parseRegion(Grid<Character> grid) {
        UndirectedGraph<Point2D> graph = new UndirectedGraph<>();
        List<Point2D> robots = new ArrayList<>();
        List<Point2D> shelters = new ArrayList<>();
        for (int y = 0; y < grid.height; y++) {
            for (int x = 0; x < grid.width; x++) {
                char c = grid.get(x, y);
                if (c == '#') continue;
                Point2D p = new Point2D(x, y);
                graph.node(p);
                if (c == '@') robots.add(p);
                if (c == 'S') shelters.add(p);
                // relie à droite et en dessous : chaque arête n'est créée qu'une fois
                for (Point2D n : List.of(new Point2D(x + 1, y), new Point2D(x, y + 1))) {
                    if (grid.isInBounds(n) && grid.get(n) != '#') graph.addEdge(p, n);
                }
            }
        }
        return new Region(grid, graph, robots, shelters);
    }

    /** Résumé de chaque région et de ses zones (composantes connexes) : pour vérifier le parsing. */
    private static void printRegions(List<Region> regions) {
        for (int i = 0; i < regions.size(); i++) {
            Region r = regions.get(i);
            System.out.println("Région " + (i + 1) + " : " + r.grid().width + " x " + r.grid().height
                + ", " + r.graph().size() + " nœuds, " + r.graph().edgeCount() + " arêtes, "
                + r.robots().size() + " robots, " + r.shelters().size() + " abris");
            System.out.println("  robots : " + r.robots());
            System.out.println("  abris  : " + r.shelters());
            for (Set<Point2D> zone : r.graph().connectedComponents()) {
                long robots = r.robots().stream().filter(zone::contains).count();
                long shelters = r.shelters().stream().filter(zone::contains).count();
                System.out.println("  zone de " + zone.size() + " cases : "
                    + robots + " robot(s), " + shelters + " abri(s)");
            }
        }
    }

    // Exemples de parsing courants:
    //
    // Grid de caractères:
    //   Grid<Character> grid = Grid.fromLines(lines);
    //
    // Grid de chiffres:
    //   Grid<Integer> grid = Grid.fromDigits(lines);
    //
    // Extraction de nombres:
    //   List<Integer> nums = InputReader.extractInts(line);
    //
    // Groupes séparés par lignes vides:
    //   List<List<String>> groups = InputReader.splitByEmptyLines(lines);
    //
    // Parsing regex:
    //   InputReader.match(line, "(\\w+) (\\d+)").ifPresent(groups -> {...});
    //
    // Graphe non orienté (degrés, distances, composantes) ou orienté (racines, SCC, tri topologique):
    //   UndirectedGraph<String> graph = new UndirectedGraph<>();  graph.addEdge(a, b);
    //   DirectedGraph<String> dag = new DirectedGraph<>();        dag.addEdge(from, to);
    //
    // Système d'équations linéaires (inconnues nommées, x et y ensemble):
    //   LinearSystem<String> sys = new LinearSystem<>(2);  sys.equation().plus("A", 2).minus("B").equalsTo(10, 4);
    //   LinearSystem.Solution<String> sol = sys.solve();  sol.longValue("A", 0);
}
