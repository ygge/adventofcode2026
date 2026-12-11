import util.Util;

void main() {
    Util.verifySubmission();
    var input = Util.readStrings();
    //Util.submitPart1(part1(input));
    Util.submitPart2(part2(input));
}

private int part2(List<String> input) {
    List<Long> list = new ArrayList<>();
    list.add(2026L);
    for (String ins : input.reversed()) {
        var newList = new ArrayList<Long>();
        var split = ins.substring(6).split(" ");
        var add = split[1].equals("+");
        long other;
        if (split[0].equals("acc")) {
            other = Long.parseLong(split[2]);
        } else {
            other = Long.parseLong(split[0]);
        }
        for (Long value : list) {
            newList.addAll(calc(value, split, add, other));
        }
    }
    return list.size();
}

private List<Long> calc(Long value, String[] split, boolean add, long other) {
}

private long part1(List<String> input) {
    long acc = 2026;
    for (String ins : input) {
        var split = ins.substring(6).split(" ");
        if (split.length > 3) {
            var greater = split[5].equals(">");
            var value = Long.parseLong(split[6]);
            if (greater && acc <= value) {
                continue;
            } else if (!greater && acc >= value) {
                continue;
            }
        }
        var add = split[1].equals("+");
        long other;
        if (split[0].equals("acc")) {
            other = Long.parseLong(split[2]);
        } else {
            other = Long.parseLong(split[0]);
        }
        if (add) {
            acc += other;
        } else if (split[0].equals("acc")) {
            acc -= other;
        } else {
            acc = other - acc;
        }
    }
    return acc;
}
