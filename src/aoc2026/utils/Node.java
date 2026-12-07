package aoc2026.utils;

import java.util.*;

/**
 * Nœud de graphe : un identifiant, ses enfants (arcs sortants) et ses parents (arcs entrants).
 * Dans un {@link UndirectedGraph}, chaque arête est stockée dans les deux sens :
 * enfants = parents = voisins (utiliser neighbors() / degree()).
 * Les nœuds sont créés et reliés par le graphe, jamais directement.
 */
public final class Node<T> {

    private final T id;
    private final List<Node<T>> children = new ArrayList<>();
    private final List<Node<T>> parents = new ArrayList<>();

    Node(T id) {
        this.id = id;
    }

    /** Crée l'arc this -> child (appelé par DirectedGraph). */
    void link(Node<T> child) {
        children.add(child);
        child.parents.add(this);
    }

    public T id() {
        return id;
    }

    /** Enfants dans l'ordre d'ajout (lecture seule). */
    public List<Node<T>> children() {
        return Collections.unmodifiableList(children);
    }

    /** Parents dans l'ordre d'ajout (lecture seule). */
    public List<Node<T>> parents() {
        return Collections.unmodifiableList(parents);
    }

    public List<T> childIds() {
        return children.stream().map(Node::id).toList();
    }

    public List<T> parentIds() {
        return parents.stream().map(Node::id).toList();
    }

    /** Voisins (graphe non orienté) : identiques aux enfants. */
    public List<Node<T>> neighbors() {
        return children();
    }

    public List<T> neighborIds() {
        return childIds();
    }

    /** Nombre de voisins (graphe non orienté). */
    public int degree() {
        return children.size();
    }

    /** Vrai si un arc this -> other existe. */
    public boolean isLinkedTo(Node<T> other) {
        return children.contains(other);
    }

    public int outDegree() {
        return children.size();
    }

    public int inDegree() {
        return parents.size();
    }

    /** Aucun arc entrant. */
    public boolean isRoot() {
        return parents.isEmpty();
    }

    /** Aucun arc sortant. */
    public boolean isLeaf() {
        return children.isEmpty();
    }

    @Override
    public String toString() {
        return String.valueOf(id);
    }
}
