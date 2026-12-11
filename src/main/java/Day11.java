import util.Util;

void main() {
    Util.verifySubmission();

    var input = Util.toStringList("acc = acc + 48 if acc < 460\n" +
            "acc = 1538 - acc\n" +
            "acc = 2109 - acc if acc > 1055\n" +
            "acc = acc + 513\n" +
            "acc = acc + -8 if acc > 1554\n" +
            "acc = 3937 - acc\n" +
            "acc = 4773 - acc if acc > 2385\n" +
            "acc = acc + 1 if acc > 2380\n" +
            "acc = 4765 - acc if acc < 2382\n" +
            "acc = acc + -1 if acc < 2384\n" +
            "acc = 4769 - acc if acc < 2385\n" +
            "acc = acc + -359");

    //var input = Util.readStrings();
    //Util.submitPart1(part1(input));
    Util.submitPart2(part2(input));
}

private long part2(List<String> input) {
    Set<Series> current = new HashSet<>();
    current.add(new Series(2026L, 1));
    for (String ins : input.reversed()) {
        var newCurrent = new HashSet<Series>();
        var split = ins.substring(6).split(" ");
        var add = split[1].equals("+");
        long other;
        if (split[0].equals("acc")) {
            other = Long.parseLong(split[2]);
        } else {
            other = Long.parseLong(split[0]);
        }
        for (var value : current) {
            newCurrent.addAll(calc(value, split, add, other));
        }
        current = new HashSet<>();
        var list = newCurrent.stream()
                .sorted(Comparator.comparingLong(s -> s.start))
                .toList();
        Series c = null;
        for (Series series : list) {
            if (c == null) {
                c = series;
            } else if (c.start + c.length == series.start) {
                c = new Series(c.start, c.length + series.length);
            } else {
                current.add(c);
                c = series;
            }
        }
        current.add(c);
        System.out.printf("after '%s' got %s%n", ins, current);
    }
    return current.stream()
            .map(p -> p.length)
            .reduce(0L, Long::sum);
}

private Set<Series> calc(Series value, String[] split, boolean add, long other) {
    Series start;
    if (add) {
        start = new Series(value.start - other, value.length);
    } else if (split[0].equals("acc")) {
        start = new Series(value.start + other, value.length);
    } else {
        start = new Series(other - value.start, value.length);
    }
    if (split.length > 3) {
        var greater = split[5].equals(">");
        var cmp = Long.parseLong(split[6]);
        var possible = new HashSet<Series>();
        if (greater) {
            if (start.start > cmp) {
                possible.add(start);
            } else if (start.start + start.length - 1 > cmp) {
                possible.add(new Series(cmp + 1, start.start + start.length - cmp));
            }
            if (value.start + value.length < cmp) {
                possible.add(value);
            } else if (value.start < cmp) {
                possible.add(new Series(value.start, cmp - value.start));
            }
        } else {
            if (start.start + start.length < cmp) {
                possible.add(start);
            } else if (start.start < cmp) {
                possible.add(new Series(start.start, cmp - start.start));
            }
            if (value.start >= cmp) {
                possible.add(value);
            } else if (value.start + value.length - 1 >= cmp) {
                possible.add(new Series(cmp, value.start + value.length - cmp));
            }
        }
        return possible;
    }
    return Set.of(start);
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

private record Series(long start, long length) {
}