import util.Util;

import java.util.List;

public class Day4 {

    public static void main(String[] args) {
        var input = Util.readStrings();
        //Util.submitPart1(part1(input));
        Util.submitPart2(part2(input));
    }

    private static int part2(List<String> input) {
        var sb = new StringBuilder();
        for (String s : input) {
            sb.append(s);
        }
        var row = sb.toString();
        for (int s = 1; ; ++s) {
            if (canMake(row, s)) {
                return s;
            }
        }
    }

    private static int part1(List<String> input) {
        int sum = 0;
        for (String row : input) {
            for (int s = 1; ; ++s) {
                if (canMake(row, s)) {
                    sum += s;
                    break;
                }
            }
        }
        return sum;
    }

    private static boolean canMake(String row, int num) {
        for (int i = 0; i < num; ++i) {
            char c = row.charAt(i);
            for (int j = i + num; j < row.length(); j += num) {
                char cc = row.charAt(j);
                if (c == '?' && cc != '?') {
                    c = cc;
                } else if (c != '?' && cc != '?' && c != cc) {
                    return false;
                }
            }
        }
        return true;
    }
}
