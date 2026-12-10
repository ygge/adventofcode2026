import util.Direction;
import util.Pos;
import util.Util;

void main() {
    var board = Util.readBoard();
    Util.submitPart1(part1(board));
    Util.submitPart2(part2(board));
}

private long part2(char[][] board) {
    long total = 1;
    int s = 0;
    for (int y = 0; y < board.length; ++y) {
        if (board[y].length == 0) {
            var b = copyBoard(board, s, y);
            total *= cost2(b);
            s = y + 1;
        }
    }
    var b = copyBoard(board, s, board.length);
    total *= cost2(b);
    return total;
}

private long part1(char[][] board) {
    long total = 1;
    long sum = 0;
    for (int y = 0; y < board.length; ++y) {
        if (board[y].length == 0 && sum != 0) {
            total *= sum;
            sum = 0;
        }
        for (int x = 0; x < board[y].length; ++x) {
            if (board[y][x] == '@') {
                sum += cost(board, new Pos(x, y));
            }
        }
    }
    if (sum != 0) {
        total *= sum;
    }
    return total;
}

private long cost2(char[][] board) {
    var start = new ArrayList<Pos>();
    var len = new HashMap<Pos, Integer>();
    for (int y = 0; y < board.length; ++y) {
        for (int x = 0; x < board[y].length; ++x) {
            if (board[y][x] == '@') {
                start.add(new Pos(x, y));
            } else if (board[y][x] == 'S') {
                calcPos(board, new Pos(x, y), len, 0);
            }
        }
    }
    var list = new PriorityQueue<Node2>((n1, n2) ->
            (n1.steps + n1.pos.stream().map(len::get).max(Comparator.comparingInt(p -> p)).orElseThrow())
                    - (n2.steps + n2.pos.stream().map(len::get).max(Comparator.comparingInt(p -> p)).orElseThrow()));
    var seen = new HashMap<List<Pos>, Integer>();
    list.add(new Node2(start, 0));
    var best = Integer.MAX_VALUE;
    while (!list.isEmpty()) {
        var n = list.remove();
        int totalSteps = n.steps + n.pos.stream().map(len::get).max(Comparator.comparingInt(p -> p)).orElseThrow();
        if (totalSteps > best) {
            continue;
        }
        var s = seen.get(n.pos);
        if (s == null || s > totalSteps) {
            seen.put(n.pos, totalSteps);
            for (Direction dir : Direction.values()) {
                var np = n.pos.stream()
                        .map(p -> {
                            var pp = p.move(dir);
                            if (board[pp.y][pp.x] == '.' || board[pp.y][pp.x] == '@' || board[pp.y][pp.x] == 'S') {
                                return pp;
                            }
                            return p;
                        })
                        .toList();
                if (np.stream().allMatch(p -> board[p.y][p.x] == 'S')) {
                    best = Math.min(best, n.steps + 1);
                }
                list.add(new Node2(np, n.steps + 1));
            }
        }
    }
    return best;
}

private void calcPos(char[][] board, Pos pos, Map<Pos, Integer> map, int len) {
    map.put(pos, len);
    for (Direction dir : Direction.values()) {
        var newPos = pos.move(dir);
        if ((board[newPos.y][newPos.x] == '.' || board[newPos.y][newPos.x] == '@')
                && !map.containsKey(newPos)) {
            calcPos(board, newPos, map, len + 1);
        }
    }
}

private char[][] copyBoard(char[][] board, int y1, int y2) {
    var b = new char[y2 - y1][board[y1].length];
    for (int y = 0; y < b.length; ++y) {
        System.arraycopy(board[y1 + y], 0, b[y], 0, b[y].length);
    }
    return b;
}

private long cost(char[][] board, Pos pos) {
    var seen = new HashSet<Pos>();
    var list = new LinkedList<Node>();
    list.add(new Node(pos, 0));
    while (!list.isEmpty()) {
        var n = list.pop();
        if (seen.add(n.pos)) {
            for (Direction dir : Direction.values()) {
                var np = n.pos.move(dir);
                if (board[np.y][np.x] == 'S') {
                    return n.steps + 1;
                } else if (board[np.y][np.x] == '.') {
                    list.add(new Node(np, n.steps + 1));
                }
            }
        }
    }
    throw new IllegalStateException();
}

private record Node(Pos pos, int steps) {
}

private record Node2(List<Pos> pos, int steps) {
}
