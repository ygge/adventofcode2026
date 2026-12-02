import util.Util;

import java.util.HashMap;
import java.util.List;

public class Day2 {

    private static final List<Character> STEPS = List.of('r', 'o', 'y', 'g', 'b', 'v');

    public static void main(String[] args) {
        var input = Util.readString();
        Util.submitPart1(part1(input));
        Util.submitPart2(part2(input));
    }

    private static int part2(String input) {
        var map = new HashMap<Character, Integer>();
        for (int i = 0; i < input.length(); ++i) {
            var c = input.charAt(i);
            map.put(c, map.getOrDefault(c, 0) + 1);
        }
        int steps = 0;
        steps += 6 * map.getOrDefault('r', 0);
        for (int j = STEPS.size() - 1; j > 0; --j) {
            steps += 6 * map.getOrDefault(STEPS.get(j), 0) - 1;
        }
        return steps;
    }

    private static int part1(String input) {
        int index = 0;
        int steps = 0;
        int p = 0;
        while (index < input.length()) {
            char cc = input.charAt(index++);
            int i = STEPS.indexOf(cc);
            if (i == p) {
                steps += 6;
            } else if (i > p) {
                steps += i - p;
            } else {
                steps += 6 - (p - i);
            }
            p = i;
        }
        return steps;
    }
}
