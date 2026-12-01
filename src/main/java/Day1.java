import util.Util;

import java.util.*;

public class Day1 {

    public static void main(String[] args) {
        var input = Util.readInts();
        Util.submitPart1(part1(input));
        Util.submitPart2(part2(input));
    }

    private static int part2(List<Integer> input) {
        var sorted = getSortedList(input);
        int p = 1;
        for (int i = 0; i < 3; ++i) {
            p *= sorted.get(i).getKey();
        }
        return p;
    }

    private static int part1(List<Integer> input) {
        var sorted = getSortedList(input);
        int p = 1;
        for (int i = 0; i < 3; ++i) {
            p *= sorted.get(sorted.size() - 1 - i).getKey();
        }
        return p;
    }

    private static List<Map.Entry<Integer, Integer>> getSortedList(List<Integer> input) {
        var map = new HashMap<Integer, Integer>();
        for (Integer i : input) {
            map.put(i, map.getOrDefault(i, 0) + 1);
        }
        return map.entrySet()
                .stream()
                .sorted((a, b) -> {
                    if (Objects.equals(a.getValue(), b.getValue())) {
                        return 0;
                    }
                    return a.getValue() < b.getValue() ? -1 : 1;
                })
                .toList();
    }
}
