package dev.kaldiroglu.dp.structural.flyweight.forest.problem;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A forest of self-contained trees. Every call to {@link #plant} allocates a whole one. */
public class Forest {

    private final List<Tree> trees = new ArrayList<>();

    public void plant(int x, int y, String name, String color, byte[] texture) {
        trees.add(new Tree(x, y, name, color, texture));
    }

    public void render() {
        for (Tree t : trees) {
            t.draw();
        }
    }

    public int size() {
        return trees.size();
    }

    /** Kinds of tree planted: distinct name and color pairs, counted by value. */
    public int distinctKinds() {
        Set<List<String>> kinds = new HashSet<>();
        for (Tree t : trees) {
            kinds.add(List.of(t.name(), t.color()));
        }
        return kinds.size();
    }

    /** Total texture bytes held by the forest — the number the solution has to beat. */
    public long textureBytes() {
        long total = 0;
        for (Tree t : trees) {
            total += t.textureBytes();
        }
        return total;
    }
}
