package com.legacybridge;

import java.util.Arrays;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.IntFunction;




public final class LegacyShapelessMatcher {
    private LegacyShapelessMatcher() {}


    public interface SourceEntry {
        void legacybridge$enableSourceMatching();
    }

    public static <I,S> boolean matches(List<I> ingredients, int slots, IntFunction<S> read,
                                        BiPredicate<I,S> accepts) {
        int count = ingredients.size();
        if (count < 1 || count > slots || count > 256) return false;
        int occupied = 0;
        for (int i = 0; i < slots; i++) if (read.apply(i) != null && ++occupied > count) return false;
        if (occupied != count) return false;
        int[] assigned = new int[count], visited = new int[count];
        Arrays.fill(assigned, -1);
        for (int slot = 0; slot < slots; slot++) {
            if (read.apply(slot) != null &&
                !place(slot, slot + 1, ingredients, read, accepts, assigned, visited)) return false;
        }
        return true;
    }

    private static <I,S> boolean place(int slot, int pass, List<I> ingredients, IntFunction<S> read,
                                        BiPredicate<I,S> accepts, int[] assigned, int[] visited) {
        S stack = read.apply(slot);
        for (int i = 0; i < assigned.length; i++) {
            if (visited[i] == pass || !accepts.test(ingredients.get(i), stack)) continue;
            visited[i] = pass;
            if (assigned[i] < 0 || place(assigned[i], pass, ingredients, read, accepts, assigned, visited)) {
                assigned[i] = slot;
                return true;
            }
        }
        return false;
    }
}
