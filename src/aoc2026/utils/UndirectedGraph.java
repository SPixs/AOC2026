package aoc2026.utils;

import java.util.*;

/**
 * Graphe non orienté explicite fait de {@link Node} : "1-2" et "2-1" désignent la même arête.
 * Chaque arête est stockée dans les deux sens (voisins = enfants = parents du nœud),
 * les doublons sont ignorés. L'ordre d'insertion des nœuds est conservé.
 */
public class UndirectedGraph<T> implements Iterable<Node<T>> {

    private final Map<T, Node<T>> nodes = new LinkedHashMap<>();
    private int edgeCount;

    // ========== CONSTRUCTION ==========

    /** Retourne le nœud d'identifiant id, en le créant s'il n'existe pas. */
    public Node<T> node(T id) {
        return nodes.computeIfAbsent(id, Node::new);
    }

    /** Retourne le nœud d'identifiant id, ou null s'il n'existe pas. */
    public Node<T> get(T id) {
        return nodes.get(id);
    }

    public boolean contains(T id) {
        return nodes.containsKey(id);
    }

    /**
     * Ajoute l'arête a - b (les nœuds sont créés si besoin).
     * @return false si l'arête existait déjà (dans un sens ou dans l'autre)
     */
    public boolean addEdge(T a, T b) {
        Node<T> na = node(a);
        Node<T> nb = node(b);
        if (na.isLinkedTo(nb)) return false;
        na.link(nb);
        if (na != nb) nb.link(na);
        edgeCount++;
        return true;
    }

    /** Ajoute les arêtes from - chaque élément de to (from est créé même si to est vide). */
    public void addEdges(T from, Collection<T> to) {
        node(from);
        for (T t : to) {
            addEdge(from, t);
        }
    }

    /** Construit un graphe depuis une liste d'adjacence (a -> [b, c] donne les arêtes a-b et a-c). */
    public static <T> UndirectedGraph<T> fromMap(Map<T, ? extends Collection<T>> adjacency) {
        UndirectedGraph<T> graph = new UndirectedGraph<>();
        adjacency.forEach(graph::addEdges);
        return graph;
    }

    // ========== REQUÊTES DE BASE ==========

    public int size() {
        return nodes.size();
    }

    public int edgeCount() {
        return edgeCount;
    }

    public Collection<Node<T>> nodes() {
        return Collections.unmodifiableCollection(nodes.values());
    }

    public Set<T> ids() {
        return Collections.unmodifiableSet(nodes.keySet());
    }

    @Override
    public Iterator<Node<T>> iterator() {
        return nodes().iterator();
    }

    /** Identifiants des voisins de id : utilisable comme fonction de voisins pour Graph.bfs / Graph.dijkstra... */
    public List<T> neighborIds(T id) {
        Node<T> n = nodes.get(id);
        return n == null ? List.of() : n.neighborIds();
    }

    public int degree(T id) {
        Node<T> n = nodes.get(id);
        return n == null ? 0 : n.degree();
    }

    /** Nœuds ayant exactement ce degré, dans l'ordre d'insertion. */
    public List<T> nodesWithDegree(int degree) {
        return nodes.values().stream().filter(n -> n.degree() == degree).map(Node::id).toList();
    }

    /** Histogramme degré -> nombre de nœuds (trié par degré). */
    public SortedMap<Integer, Integer> degreeHistogram() {
        SortedMap<Integer, Integer> histogram = new TreeMap<>();
        for (Node<T> n : nodes.values()) {
            histogram.merge(n.degree(), 1, Integer::sum);
        }
        return histogram;
    }

    // ========== DISTANCES ET CHEMINS ==========

    /** Distance (en arêtes) de from à chaque nœud atteignable, from compris (0). */
    public Map<T, Integer> distancesFrom(T from) {
        Map<T, Integer> dist = new LinkedHashMap<>();
        Node<T> start = nodes.get(from);
        if (start == null) return dist;
        Deque<Node<T>> queue = new ArrayDeque<>();
        dist.put(from, 0);
        queue.add(start);
        while (!queue.isEmpty()) {
            Node<T> n = queue.poll();
            int d = dist.get(n.id());
            for (Node<T> v : n.neighbors()) {
                if (!dist.containsKey(v.id())) {
                    dist.put(v.id(), d + 1);
                    queue.add(v);
                }
            }
        }
        return dist;
    }

    /** Un plus court chemin [from, ..., to] (BFS), ou liste vide si to n'est pas atteignable. */
    public List<T> shortestPath(T from, T to) {
        Node<T> start = nodes.get(from);
        Node<T> end = nodes.get(to);
        if (start == null || end == null) return List.of();
        Map<Node<T>, Node<T>> previous = new HashMap<>();
        Deque<Node<T>> queue = new ArrayDeque<>();
        previous.put(start, null);
        queue.add(start);
        while (!queue.isEmpty() && !previous.containsKey(end)) {
            Node<T> n = queue.poll();
            for (Node<T> v : n.neighbors()) {
                if (!previous.containsKey(v)) {
                    previous.put(v, n);
                    queue.add(v);
                }
            }
        }
        if (!previous.containsKey(end)) return List.of();
        LinkedList<T> path = new LinkedList<>();
        for (Node<T> n = end; n != null; n = previous.get(n)) {
            path.addFirst(n.id());
        }
        return path;
    }

    /** Excentricité de id = distance au nœud le plus éloigné de sa composante. */
    public int eccentricity(T id) {
        return distancesFrom(id).values().stream().mapToInt(Integer::intValue).max().orElse(0);
    }

    // ========== COMPOSANTES ET CYCLES ==========

    /** Composantes connexes, dans l'ordre d'insertion de leur premier nœud. */
    public List<Set<T>> connectedComponents() {
        List<Set<T>> components = new ArrayList<>();
        Set<T> seen = new HashSet<>();
        for (Node<T> start : nodes.values()) {
            if (seen.contains(start.id())) continue;
            Set<T> component = new LinkedHashSet<>();
            Deque<Node<T>> stack = new ArrayDeque<>();
            stack.push(start);
            seen.add(start.id());
            while (!stack.isEmpty()) {
                Node<T> n = stack.pop();
                component.add(n.id());
                for (Node<T> v : n.neighbors()) {
                    if (seen.add(v.id())) stack.push(v);
                }
            }
            components.add(component);
        }
        return components;
    }

    public boolean isConnected() {
        return connectedComponents().size() <= 1;
    }

    /** Vrai si le graphe contient au moins un cycle (arêtes > nœuds - composantes). */
    public boolean hasCycle() {
        return edgeCount > nodes.size() - connectedComponents().size();
    }

    // ========== DIVERS ==========

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Node<T> n : nodes.values()) {
            sb.append(n.id()).append(" - ").append(n.neighborIds()).append('\n');
        }
        return sb.toString();
    }
}
