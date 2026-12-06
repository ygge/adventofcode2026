import util.Pos;
import util.Util;

private static final Map<Integer, Pos> POSITIONS = Map.of(
        1, new Pos(47, 30),
        2, new Pos(29, 59),
        3, new Pos(56, 35)
);

void main() {
    /*
    Util.verifySubmission();
    var input = Util.toStringList("7-8\n" +
            "6-9,8\n" +
            "1-4,6\n" +
            "5-7,6,2\n" +
            "9-2,4\n" +
            "3-1\n" +
            "8-3");
     */
    var input = Util.readStrings();
    //Util.submitPart1(part1(input));
    Util.submitPart2(part2(input));
}

private String part2(List<String> input) {
    var map = parseMap(input);
    var corners = findCorners(map);
    for (Integer corner : corners) {
        var neighbours = map.get(corner).stream().toList();
        var a = neighbours.get(0);
        var b = neighbours.get(1);
        var posMap = new HashMap<Integer, Pos>();
        posMap.put(corner, new Pos(0, 0));
        posMap.put(a, new Pos(0, 1));
        posMap.put(b, new Pos(1, 0));
        var delta = calc(posMap, map);
        if (delta != null) {
            var goal = posMap.get(2026);
            return String.format("%d,%d", goal.x + delta.x, goal.y + delta.y);
        }
        posMap = new HashMap<>();
        posMap.put(corner, new Pos(0, 0));
        posMap.put(b, new Pos(0, 1));
        posMap.put(a, new Pos(1, 0));
        delta = calc(posMap, map);
        if (delta != null) {
            var goal = posMap.get(2026);
            return String.format("%d,%d", goal.x + delta.x, goal.y + delta.y);
        }
    }
    throw new IllegalStateException("No answer found");
}

private Pos calc(Map<Integer, Pos> posMap, Map<Integer, Set<Integer>> map) {
    boolean lastRow = false;
    for (int y = 0; ; ++y) {
        if (posMap.size() == map.size()) {
            break;
        }
        if (lastRow) {
            break;
        }
        var finalY = y;
        for (int x = 2; ; ++x) {
            var finalX = x;
            var seen = posMap.entrySet().stream()
                    .filter(p -> p.getValue().x < finalX || p.getValue().y < finalY)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toSet());
            int n1;
            try {
                n1 = findNode(posMap, new Pos(x - 1, y));
            } catch (NoSuchElementException e) {
                break;
            }
            int n2 = findNode(posMap, new Pos(x - 2, y + 1));
            var nodes1 = new HashSet<>(map.get(n1));
            nodes1.removeAll(seen);
            var nodes2 = new HashSet<>(map.get(n2));
            nodes2.removeAll(seen);
            if (nodes1.isEmpty()) {
                break;
            }
            if (nodes1.size() == 1) {
                var n = nodes1.stream().toList().getFirst();
                posMap.put(n, new Pos(x - 1, y + 1));
                if (lastRow || x == 2) {
                    lastRow = true;
                    continue;
                } else {
                    break;
                }
            }
            var list = nodes1.stream().toList();
            var a = list.get(0);
            var b = list.get(1);
            if (nodes2.contains(a)) {
                posMap.put(a, new Pos(x - 1, y + 1));
                posMap.put(b, new Pos(x, y));
            } else {
                posMap.put(b, new Pos(x - 1, y + 1));
                posMap.put(a, new Pos(x, y));
            }
            if (x == 2) {
                nodes2.remove(a);
                nodes2.remove(b);
                if (!nodes2.isEmpty()) {
                    var p = nodes2.stream().toList().getFirst();
                    posMap.put(p, new Pos(0, y + 2));
                }
            }
        }
    }
    Pos delta = null;
    for (Map.Entry<Integer, Pos> entry : POSITIONS.entrySet()) {
        var pos = posMap.get(entry.getKey());
        if (delta == null) {
            delta = new Pos(entry.getValue().x - pos.x, entry.getValue().y - pos.y);
        } else if (entry.getValue().x - delta.x != pos.x || entry.getValue().y - delta.y != pos.y) {
            return null;
        }
    }
    return delta;
}

private int findNode(Map<Integer, Pos> posMap, Pos pos) {
    return posMap.entrySet().stream()
            .filter(e -> e.getValue().equals(pos))
            .map(Map.Entry::getKey)
            .findFirst()
            .orElseThrow();
}

private int part1(List<String> input) {
    var map = parseMap(input);
    int size = map.size();
    int len = (int)Math.sqrt(size) / 2;
    var n = findCorner(map);
    var seen = new HashSet<Integer>();
    for (int i = 0; i < len; ++i) {
        var nodes = new HashSet<>(map.get(n));
        nodes.removeAll(seen);
        var list = nodes.stream().toList();
        var a = list.get(0);
        var b = list.get(1);
        seen.add(a);
        seen.add(b);
        n = findNeighbor(a, b, n, map);
    }
    return n;
}

private List<Integer> findCorners(Map<Integer, Set<Integer>> map) {
    return map.entrySet().stream()
            .filter(e -> e.getValue().size() == 2)
            .map(Map.Entry::getKey)
            .toList();
}

private static HashMap<Integer, Set<Integer>> parseMap(List<String> input) {
    var map = new HashMap<Integer, Set<Integer>>();
    for (String row : input) {
        var split = row.split("-");
        var a = Integer.parseInt(split[0]);
        var n = Arrays.stream(split[1].split(","))
                .map(Integer::parseInt)
                .toList();
        if (!map.containsKey(a)) {
            map.put(a, new HashSet<>());
        }
        for (Integer i : n) {
            map.get(a).add(i);
            if (!map.containsKey(i)) {
                map.put(i, new HashSet<>());
            }
            map.get(i).add(a);
        }
    }
    return map;
}

private Integer findNeighbor(Integer nodeA, Integer nodeB, Integer prev, HashMap<Integer, Set<Integer>> map) {
    var a = map.get(nodeA);
    var b = map.get(nodeB);
    var t = new HashSet<>(a);
    t.retainAll(b);
    t.remove(prev);
    if (t.size() != 1) {
        throw new IllegalStateException("No new node found");
    }
    return t.stream().findFirst().orElseThrow();
}

private Integer findCorner(Map<Integer, Set<Integer>> map) {
    for (Map.Entry<Integer, Set<Integer>> entry : map.entrySet()) {
        if (entry.getValue().size() == 2) {
            return entry.getKey();
        }
    }
    throw new IllegalStateException("No corner found");
}
