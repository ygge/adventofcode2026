import util.Direction;
import util.Pos;
import util.Util;

void main() {
    var input = Util.readStrings();
    Util.submitPart1(part1(input));
}

private long part1(List<String> input) {
    int index = 0;
    var map = new HashMap<Character, Room>();
    while (index < input.size()) {
        index = parseRoom(index, input, map);
    }
    var cost = new HashMap<Character, Map<Move, Long>>();
    for (Room room : map.values()) {
        cost.put(room.name, room.moves);
    }
    for (int i = 0; i < 9; ++i) {
        var newCost = new HashMap<Character, Map<Move, Long>>();
        for (Room room : map.values()) {
            newCost.put(room.name, new HashMap<>());
            for (Direction in : Direction.values()) {
                for (Direction out : Direction.values()) {
                    Long best = calcBestMove(room, in, out, cost);
                    if (best != null) {
                        newCost.get(room.name).put(new Move(in, out), best);
                    }
                }
            }
        }
        cost = newCost;
    }
    return cost.get('T').get(new Move(Direction.LEFT, Direction.RIGHT));
}

private Long calcBestMove(Room room, Direction in, Direction out, HashMap<Character, Map<Move, Long>> cost) {
    var start = calcPos(in, room);
    var goal = calcPos(out, room);
    var seen = new HashMap<RecSeen, Long>();
    var queue = new LinkedList<RecNode>();
    var recNode = new RecNode(start, in, 0);
    queue.add(recNode);
    Long best = null;
    while (!queue.isEmpty()) {
        var node = queue.pop();
        var prev = seen.getOrDefault(new RecSeen(node.pos, node.in), Long.MAX_VALUE);
        if (node.steps < prev) {
            seen.put(new RecSeen(node.pos, node.in), node.steps);
            if (node.pos.equals(goal) && cost.get(room.rec[node.pos.y][node.pos.x]).containsKey(new Move(node.in, out))) {
                var steps = node.steps + cost.get(room.rec[node.pos.y][node.pos.x]).get(new Move(node.in, out));
                if (best == null || best >= steps) {
                    best = steps;
                }
            } else {
                for (Direction newOut : Direction.values()) {
                    if (newOut != node.in) {
                        var newPos = node.pos.move(newOut);
                        if (newPos.y >= 0 && newPos.y < room.rec.length
                                && newPos.x >= 0 && newPos.x < room.rec[0].length
                                && cost.get(room.rec[node.pos.y][node.pos.x]).containsKey(new Move(node.in, newOut))) {
                            var steps = node.steps + cost.get(room.rec[node.pos.y][node.pos.x]).get(new Move(node.in, newOut)) + 1;
                            queue.add(new RecNode(newPos, newOut.reverse(), steps));
                        }
                    }
                }
            }
        }
    }
    return best;
}

private Pos calcPos(Direction dir, Room room) {
    var x = switch (dir) {
        case UP, DOWN -> room.rec[0].length / 2;
        case LEFT -> 0;
        case RIGHT -> room.rec[0].length - 1;
    };
    var y = switch (dir) {
        case LEFT, RIGHT -> room.rec.length / 2;
        case UP -> 0;
        case DOWN -> room.rec[0].length - 1;
    };
    return new Pos(x, y);
}

private int parseRoom(int index, List<String> input, Map<Character, Room> map) {
    var name = input.get(index);
    var c = name.charAt(6);
    var list = new ArrayList<char[]>();
    int s = 2;
    for (; s < input.size(); ++s) {
        if (input.get(index + s).isEmpty()) {
            break;
        }
        list.add(input.get(index + s).toCharArray());
    }
    var rec = new char[list.size()][list.getFirst().length];
    for (int i = 0; i < list.size(); ++i) {
        rec[i] = list.get(i);
    }
    var mun = new char[rec.length][rec[0].length];
    for (int i = 0; i < rec.length; ++i) {
        mun[i] = input.get(index + rec.length + 3 + i).toCharArray();
    }
    var moves = new HashMap<Move, Long>();
    for (Direction in : Direction.values()) {
        for (Direction out : Direction.values()) {
            var steps = calcMove(mun, in, out);
            if (steps != -1) {
                moves.put(new Move(in, out), (long)steps);
            }
        }
    }
    map.put(c, new Room(c, rec, mun, moves));
    return index + rec.length * 2 + 5;
}

private int calcMove(char[][] board, Direction in, Direction out) {
    if (in == out) {
        return -1;
    }
    var start = findEmpty(board, in);
    var goal = findEmpty(board, out);
    var seen = new HashSet<Pos>();
    var queue = new LinkedList<Node>();
    queue.add(new Node(start, 0));
    while (!queue.isEmpty()) {
        var node = queue.pop();
        if (!seen.add(node.pos)) {
            continue;
        }
        if (node.pos.equals(goal)) {
            return node.steps;
        }
        for (Direction dir : Direction.values()) {
            var n = node.pos.move(dir);
            if (n.y >= 0 && n.y < board.length && n.x >= 0 && n.x < board[n.y].length && board[n.y][n.x] == '.') {
                queue.add(new Node(n, node.steps + 1));
            }
        }
    }
    return -1;
}

private Pos findEmpty(char[][] board, Direction toFind) {
    var len = switch (toFind) {
        case UP, DOWN -> board[0].length;
        case LEFT, RIGHT -> board.length;
    };
    for (int i = 0; i < len; ++i) {
        var x = switch(toFind) {
            case UP, DOWN -> i;
            case LEFT -> 0;
            case RIGHT -> board[0].length - 1;
        };
        var y = switch(toFind) {
            case UP -> 0;
            case DOWN -> board.length - 1;
            case LEFT, RIGHT -> i;
        };
        if (board[y][x] == '.') {
            return new Pos(x, y);
        }
    }
    throw new IllegalStateException(String.format("No empty space for dir=%s", toFind));
}

private record Room(char name, char[][] rec, char[][] mun, Map<Move, Long> moves) {
}

private record Move(Direction in, Direction out) {
}

private record Node(Pos pos, int steps) {
}

private record RecNode(Pos pos, Direction in, long steps) {
}

private record RecSeen(Pos pos, Direction in) {
}
