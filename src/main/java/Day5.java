import util.Util;

void main() {
    var input = Util.readString();
    Util.submitPart1(part1(input));
    Util.submitPart2(part2(input));
}

private static int part2(String input) {
    var buttons = Arrays.stream(input.split(" "))
            .map(s -> s.substring(1, s.length() - 1))
            .toList();
    var set = new HashSet<Integer>();
    set.add(0);
    while (true) {
        var size = set.size();
        var nums = set.stream().toList();
        for (String button : buttons) {
            for (Integer num : nums) {
                int res = calc(button, num);
                if (Integer.toString(res).length() <= 4) {
                    set.add(res);
                }
            }
        }
        if (set.size() == size) {
            break;
        }
    }
    return set.stream()
            .reduce(0, Integer::sum);
}

private static int part1(String input) {
    var buttons = Arrays.stream(input.split(" "))
            .map(s -> s.substring(1, s.length() - 1))
            .toList();
    var set = new HashSet<Integer>();
    for (int i = 0; i < buttons.size(); ++i) {
        calc(buttons, List.of(buttons.get(i)), set);
    }
    return set.stream()
            .reduce(0, Integer::sum);
}

private static void calc(List<String> buttons, List<String> ins, Set<Integer> set) {
    if (ins.size() == 3) {
        calc(ins, set);
        return;
    }
    for (int j = 0; j < buttons.size(); ++j) {
        calc(buttons, list(ins, buttons.get(j)), set);
    }
}

private static void calc(List<String> ins, Set<Integer> set) {
    int num = 0;
    for (String in : ins) {
        num = calc(in, num);
    }
    set.add(num);
}

private static int calc(String in, int num) {
    if (in.equals("oct")) {
        var s = Integer.toString(num, 8);
        return Integer.parseInt(s);
    } else if (in.equals("bksp")) {
        if (num > 9) {
            var s = Integer.toString(num);
            return Integer.parseInt(s.substring(0, s.length() - 1));
        } else {
            return 0;
        }
    } else if (in.contains("->")) {
        var from = in.charAt(0);
        var to = in.charAt(in.length() - 1);
        var s = Integer.toString(num);
        return Integer.parseInt(s.replace(from, to));
    } else if (in.charAt(0) == '/') {
        return num / (in.charAt(1) - '0');
    } else if (in.charAt(0) == '*') {
        return num * (in.charAt(1) - '0');
    }
    return num * 10 + (in.charAt(0) - '0');
}

private static List<String> list(List<String> ins, String s) {
    var list = new ArrayList<>(ins);
    list.add(s);
    return list;
}
