package aoc2026.utils;

import java.util.*;

/**
 * Graphe orienté explicite fait de {@link Node} : construction,
 * racines/feuilles, accessibilité, cycles, composantes fortement connexes,
 * tri topologique et comptage de chemins.
 * L'ordre d'insertion des nœuds est conservé partout où c'est possible.
 * Les parcours sont itératifs (pas de StackOverflow sur les grands inputs),
 * sauf countPaths qui est récursif.
 */
public class DirectedGraph<T> implements Iterable<Node<T>> {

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
     * Ajoute l'arc from -> to (les nœuds sont créés si besoin). Comme dans UndirectedGraph,
     * un arc déjà présent est ignoré : pas d'arcs multiples (countPaths ne les compte donc qu'une fois).
     * @return false si l'arc existait déjà
     */
    public boolean addEdge(T from, T to) {
        Node<T> a = node(from);
        Node<T> b = node(to);
        if (a.isLinkedTo(b)) return false;
        a.link(b);
        edgeCount++;
        return true;
    }

    /** Ajoute les arcs from -> chaque élément de to (from est créé même si to est vide). */
    public void addEdges(T from, Collection<T> to) {
        node(from);
        for (T t : to) {
            addEdge(from, t);
        }
    }

    /** Construit un graphe depuis une liste d'adjacence. */
    public static <T> DirectedGraph<T> fromMap(Map<T, ? extends Collection<T>> adjacency) {
        DirectedGraph<T> graph = new DirectedGraph<>();
        adjacency.forEach(graph::addEdges);
        return graph;
    }

    /** Copie du graphe avec tous les arcs inversés (mêmes nœuds, même ordre). */
    public DirectedGraph<T> reversed() {
        DirectedGraph<T> graph = new DirectedGraph<>();
        nodes.keySet().forEach(graph::node);
        for (Node<T> n : nodes.values()) {
            for (Node<T> c : n.children()) {
                graph.addEdge(c.id(), n.id());
            }
        }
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

    /** Identifiants des enfants de id : utilisable comme fonction de voisins pour Graph.bfs / Graph.bfsAll. */
    public List<T> childIds(T id) {
        Node<T> n = nodes.get(id);
        return n == null ? List.of() : n.childIds();
    }

    public List<T> parentIds(T id) {
        Node<T> n = nodes.get(id);
        return n == null ? List.of() : n.parentIds();
    }

    /** Nœuds sans arc entrant. */
    public List<T> roots() {
        return nodes.values().stream().filter(Node::isRoot).map(Node::id).toList();
    }

    /** Nœuds sans arc sortant. */
    public List<T> leaves() {
        return nodes.values().stream().filter(Node::isLeaf).map(Node::id).toList();
    }

    // ========== ACCESSIBILITÉ ==========

    /** Nœuds atteignables depuis id par au moins un arc (id inclus seulement s'il est sur un cycle). */
    public Set<T> descendants(T id) {
        return reach(nodes.get(id), true);
    }

    /** Nœuds qui atteignent id par au moins un arc (id inclus seulement s'il est sur un cycle). */
    public Set<T> ancestors(T id) {
        return reach(nodes.get(id), false);
    }

    public boolean canReach(T from, T to) {
        return descendants(from).contains(to);
    }

    /** Distance (en arcs) de from à chaque nœud atteignable, from compris (0) ; vide si from est absent. */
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
            for (Node<T> c : n.children()) {
                if (!dist.containsKey(c.id())) {
                    dist.put(c.id(), d + 1);
                    queue.add(c);
                }
            }
        }
        return dist;
    }

    /**
     * Profondeur de chaque nœud = plus petite distance depuis une racine (BFS multi-sources).
     * Les nœuds qu'aucune racine n'atteint (cycles "sources") sont absents.
     */
    public Map<T, Integer> depths() {
        Map<T, Integer> depth = new LinkedHashMap<>();
        Deque<Node<T>> queue = new ArrayDeque<>();
        for (Node<T> n : nodes.values()) {
            if (n.isRoot()) {
                depth.put(n.id(), 0);
                queue.add(n);
            }
        }
        while (!queue.isEmpty()) {
            Node<T> n = queue.poll();
            int d = depth.get(n.id());
            for (Node<T> c : n.children()) {
                if (!depth.containsKey(c.id())) {
                    depth.put(c.id(), d + 1);
                    queue.add(c);
                }
            }
        }
        return depth;
    }

    private Set<T> reach(Node<T> start, boolean forward) {
        Set<T> seen = new LinkedHashSet<>();
        if (start == null) return seen;
        Deque<Node<T>> stack = new ArrayDeque<>(forward ? start.children() : start.parents());
        while (!stack.isEmpty()) {
            Node<T> n = stack.pop();
            if (seen.add(n.id())) {
                stack.addAll(forward ? n.children() : n.parents());
            }
        }
        return seen;
    }

    // ========== CYCLES ET ORDRE TOPOLOGIQUE ==========

    /**
     * Tri topologique (Kahn) : chaque nœud apparaît avant ses enfants.
     * @throws IllegalStateException si le graphe contient un cycle
     */
    public List<T> topologicalOrder() {
        Map<Node<T>, Integer> inDegree = new HashMap<>();
        Deque<Node<T>> queue = new ArrayDeque<>();
        for (Node<T> n : nodes.values()) {
            inDegree.put(n, n.inDegree());
            if (n.isRoot()) queue.add(n);
        }
        List<T> order = new ArrayList<>(nodes.size());
        while (!queue.isEmpty()) {
            Node<T> n = queue.poll();
            order.add(n.id());
            for (Node<T> c : n.children()) {
                if (inDegree.merge(c, -1, Integer::sum) == 0) queue.add(c);
            }
        }
        if (order.size() < nodes.size()) {
            throw new IllegalStateException("Graphe cyclique : " + (nodes.size() - order.size())
                + " nœuds sur un cycle ou en aval d'un cycle");
        }
        return order;
    }

    public boolean isAcyclic() {
        return findCycle().isEmpty();
    }

    /** Un cycle quelconque [a, b, ..., z] (z -> a ferme le cycle), ou vide si le graphe est acyclique. */
    public Optional<List<T>> findCycle() {
        Set<Node<T>> done = new HashSet<>();
        Set<Node<T>> onPath = new HashSet<>();
        for (Node<T> start : nodes.values()) {
            if (done.contains(start)) continue;
            Deque<Frame<T>> path = new ArrayDeque<>();
            path.push(new Frame<>(start));
            onPath.add(start);
            while (!path.isEmpty()) {
                Frame<T> f = path.peek();
                if (f.children.hasNext()) {
                    Node<T> c = f.children.next();
                    if (onPath.contains(c)) {
                        List<T> cycle = new ArrayList<>();
                        Iterator<Frame<T>> it = path.descendingIterator();
                        boolean in = false;
                        while (it.hasNext()) {
                            Node<T> n = it.next().node;
                            if (n == c) in = true;
                            if (in) cycle.add(n.id());
                        }
                        return Optional.of(cycle);
                    }
                    if (!done.contains(c)) {
                        path.push(new Frame<>(c));
                        onPath.add(c);
                    }
                } else {
                    path.pop();
                    onPath.remove(f.node);
                    done.add(f.node);
                }
            }
        }
        return Optional.empty();
    }

    // ========== COMPOSANTES FORTEMENT CONNEXES ==========

    /**
     * Composantes fortement connexes (Tarjan itératif), en ordre topologique :
     * une composante apparaît avant toutes celles qu'elle peut atteindre.
     * Un nœud hors de tout cycle forme une composante à lui seul.
     */
    public List<List<T>> stronglyConnectedComponents() {
        Map<Node<T>, Integer> index = new HashMap<>();
        Map<Node<T>, Integer> low = new HashMap<>();
        Deque<Node<T>> stack = new ArrayDeque<>();
        Set<Node<T>> onStack = new HashSet<>();
        List<List<T>> components = new ArrayList<>();
        int counter = 0;

        for (Node<T> start : nodes.values()) {
            if (index.containsKey(start)) continue;
            Deque<Frame<T>> calls = new ArrayDeque<>();
            index.put(start, counter);
            low.put(start, counter++);
            stack.push(start);
            onStack.add(start);
            calls.push(new Frame<>(start));

            while (!calls.isEmpty()) {
                Frame<T> f = calls.peek();
                Node<T> v = f.node;
                if (f.children.hasNext()) {
                    Node<T> w = f.children.next();
                    if (!index.containsKey(w)) {
                        index.put(w, counter);
                        low.put(w, counter++);
                        stack.push(w);
                        onStack.add(w);
                        calls.push(new Frame<>(w));
                    } else if (onStack.contains(w)) {
                        low.put(v, Math.min(low.get(v), index.get(w)));
                    }
                } else {
                    calls.pop();
                    if (low.get(v).equals(index.get(v))) {
                        List<T> component = new ArrayList<>();
                        Node<T> w;
                        do {
                            w = stack.pop();
                            onStack.remove(w);
                            component.add(w.id());
                        } while (w != v);
                        components.add(component);
                    }
                    if (!calls.isEmpty()) {
                        Node<T> u = calls.peek().node;
                        low.put(u, Math.min(low.get(u), low.get(v)));
                    }
                }
            }
        }
        Collections.reverse(components); // Tarjan sort les puits d'abord
        return components;
    }

    /**
     * Graphe condensé : chaque composante fortement connexe devient un nœud (son indice
     * dans components). Le résultat est toujours acyclique, ses indices sont en ordre topologique.
     */
    public Condensation<T> condensation() {
        List<List<T>> components = stronglyConnectedComponents();
        Map<T, Integer> componentOf = new HashMap<>();
        for (int i = 0; i < components.size(); i++) {
            for (T id : components.get(i)) componentOf.put(id, i);
        }
        DirectedGraph<Integer> dag = new DirectedGraph<>();
        for (int i = 0; i < components.size(); i++) dag.node(i);
        Set<Long> seen = new HashSet<>();
        for (Node<T> n : nodes.values()) {
            int a = componentOf.get(n.id());
            for (Node<T> c : n.children()) {
                int b = componentOf.get(c.id());
                if (a != b && seen.add(((long) a << 32) | b)) dag.addEdge(a, b);
            }
        }
        return new Condensation<>(components, componentOf, dag);
    }

    /**
     * @param components  composantes en ordre topologique
     * @param componentOf indice de la composante de chaque nœud
     * @param dag         graphe des composantes (sans arc en double ni boucle)
     */
    public record Condensation<T>(List<List<T>> components, Map<T, Integer> componentOf,
                                  DirectedGraph<Integer> dag) {
        public List<T> componentOf(T id) {
            return components.get(componentOf.get(id));
        }

        /** Composantes de plus d'un nœud (vrais cycles ; les boucles a -> a ne sont pas comptées). */
        public List<List<T>> cycles() {
            return components.stream().filter(c -> c.size() > 1).toList();
        }
    }

    // ========== CHEMINS ==========

    /**
     * Nombre de chemins distincts de from à to (mémoïsé, récursif).
     * @throws IllegalStateException si un cycle est atteignable depuis from (le calcul
     *         n'aurait pas de sens) ; dans ce cas, passer par condensation()
     */
    public long countPaths(T from, T to) {
        return countPaths(nodes.get(from), nodes.get(to), new HashMap<>(), new HashSet<>());
    }

    private long countPaths(Node<T> n, Node<T> target, Map<Node<T>, Long> memo, Set<Node<T>> onPath) {
        if (n == null || target == null) return 0;
        if (n == target) return 1;
        Long cached = memo.get(n);
        if (cached != null) return cached;
        if (!onPath.add(n)) {
            throw new IllegalStateException("Cycle atteignable depuis " + n.id() + " : nombre de chemins infini");
        }
        long total = 0;
        for (Node<T> c : n.children()) {
            total += countPaths(c, target, memo, onPath);
        }
        onPath.remove(n);
        memo.put(n, total);
        return total;
    }

    // ========== DIVERS ==========

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Node<T> n : nodes.values()) {
            sb.append(n.id()).append(" -> ").append(n.childIds()).append('\n');
        }
        return sb.toString();
    }

    private static final class Frame<T> {
        final Node<T> node;
        final Iterator<Node<T>> children;

        Frame(Node<T> node) {
            this.node = node;
            this.children = node.children().iterator();
        }
    }
}
