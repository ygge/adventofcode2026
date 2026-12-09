import util.Direction;
import util.Pos;
import util.Util;

private static final Map<Character, Integer> COST = Map.of(
        '|', 2,
        '-', 3,
        'F', 5,
        '7', 7,
        'L', 11,
        'J', 13
);

void main() {
    Util.verifySubmission();
    /*
    var board = new char[][] {
            "...#..".toCharArray(),
            "......".toCharArray(),
            "F...F.".toCharArray(),
            "L..7..".toCharArray(),
            "......".toCharArray(),
            "...#..".toCharArray()
    };
     */
    /*
    var board = new char[][] {
            "..........".toCharArray(),
            ".|.F..|...".toCharArray(),
            "..|....-..".toCharArray(),
            "...L.F-..J".toCharArray(),
            "L...#...-.".toCharArray(),
            ".....-...|".toCharArray(),
            "..7#L..|..".toCharArray(),
            "|.........".toCharArray(),
            "..||..-.-.".toCharArray(),
            "..........".toCharArray()
    };
     */
    /*
    var board = new char[][] {
            "...".toCharArray(),
            ".#.".toCharArray(),
            "...".toCharArray()
    };
     */
    var board = Util.readBoard();
    //Util.submitPart1(part1(board));
    Util.submitPart2(part2(board));
}

private long part2(char[][] board) {
    addCircuits(board);
    int spaces = 0;
    var list = new ArrayList<Pos>();
    for (int y = 0; y < board.length; ++y) {
        for (int x = 0; x < board[y].length; ++x) {
            if (board[y][x] != '#') {
                if (board[y][x] == '.') {
                    list.add(new Pos(x, y));
                }
                ++spaces;
            }
        }
    }
    if (!calc(board, list, 0, spaces)) {
        printBoard(board);
        throw new RuntimeException("Could not find valid circuit");
    }
    printBoard(board);
    return calculateCost(board);
}

private void setCircuit(char[][] board, int x, int y, int spaces) {
    var seen = new HashSet<Pos>();
    seen.add(new Pos(x, y));
    var queue = new LinkedList<Pos>();
    queue.add(new Pos(x, y));
    while (!queue.isEmpty()) {
        var pos = queue.pop();
        for (Direction dir : Direction.values()) {
            var nPos = pos.move(dir);
            if (nPos.y >= 0 && nPos.y < board.length && nPos.x >= 0 && nPos.x < board[y].length
                    && !seen.contains(nPos) && board[nPos.y][nPos.x] == '.') {
                seen.add(nPos);
                queue.add(nPos);
            }
        }
    }
    var list = seen.stream()
            .sorted((p1, p2) -> {
                if (p1.y == p2.y) {
                    return p1.x - p2.x;
                }
                return p1.y - p2.y;
            })
            .toList();
    if (!calc(board, list, 0, spaces)) {
        printBoard(board);
        throw new RuntimeException(String.format("Could not find valid circuit for pos %d,%d", x, y));
    }
}

private boolean calc(char[][] board, List<Pos> list, int index, int spaces) {
    if (index == list.size()) {
        return true;
    }
    var pos = list.get(index);
    for (Character c : COST.keySet()) {
        board[pos.y][pos.x] = c;
        if (valid(board, pos)
                && calc(board, list, index + 1, spaces)
                && !loop(board, pos, spaces)) {
            return true;
        }
        board[pos.y][pos.x] = '.';
    }
    return false;
}

private boolean loop(char[][] board, Pos pos, int spaces) {
    var seen = new HashSet<Pos>();
    var loop = pos;
    Pos prev = null;
    while (true) {
        if (!seen.add(loop)) {
            if (seen.size() == spaces) {
                return false;
            }
            return true;
        }
        char c = board[loop.y][loop.x];
        if (c == '.') {
            return false;
        }
        var next = switch (c) {
            case '|' -> !loop.move(Direction.UP).equals(prev) ? loop.move(Direction.UP) : loop.move(Direction.DOWN);
            case '-' -> !loop.move(Direction.LEFT).equals(prev) ? loop.move(Direction.LEFT) : loop.move(Direction.RIGHT);
            case '7' -> !loop.move(Direction.LEFT).equals(prev) ? loop.move(Direction.LEFT) : loop.move(Direction.DOWN);
            case 'F' -> !loop.move(Direction.RIGHT).equals(prev) ? loop.move(Direction.RIGHT) : loop.move(Direction.DOWN);
            case 'J' -> !loop.move(Direction.UP).equals(prev) ? loop.move(Direction.UP) : loop.move(Direction.LEFT);
            case 'L' -> !loop.move(Direction.UP).equals(prev) ? loop.move(Direction.UP) : loop.move(Direction.RIGHT);
            default -> throw new IllegalStateException();
        };
        prev = loop;
        loop = next;
    }
}

private boolean valid(char[][] board, Pos pos) {
    return switch (board[pos.y][pos.x]) {
        case '|' -> isBlocked(board, pos.x - 1, pos.y, '|', 'J', '7', '.')
                && isBlocked(board, pos.x + 1, pos.y, '|', 'F', 'L', '.')
                && hasChar(board, pos.x, pos.y - 1, '|', '7', 'F', '.')
                && hasChar(board, pos.x, pos.y + 1, '|', 'J', 'L', '.');
        case '-' -> isBlocked(board, pos.x, pos.y - 1, '-', 'J', 'L', '.')
                && isBlocked(board, pos.x, pos.y + 1, '-', 'F', '7', '.')
                && hasChar(board, pos.x - 1, pos.y, '-', 'F', 'L', '.')
                && hasChar(board, pos.x + 1, pos.y, '-', 'J', '7', '.');
        case 'F' -> isBlocked(board, pos.x, pos.y - 1, '-', 'J', 'L', '.')
                && isBlocked(board, pos.x - 1, pos.y, '|', 'J', '7', '.')
                && hasChar(board, pos.x + 1, pos.y, '-', 'J', '7', '.')
                && hasChar(board, pos.x, pos.y + 1, '|', 'J', 'L', '.');
        case '7' -> isBlocked(board, pos.x, pos.y - 1, '-', 'J', 'L', '.')
                && isBlocked(board, pos.x + 1, pos.y, '|', 'F', 'L', '.')
                && hasChar(board, pos.x - 1, pos.y, '-', 'F', 'L', '.')
                && hasChar(board, pos.x, pos.y + 1, '|', 'J', 'L', '.');
        case 'J' -> isBlocked(board, pos.x, pos.y + 1, '-', '7', 'F', '.')
                && isBlocked(board, pos.x + 1, pos.y, '|', 'F', 'L', '.')
                && hasChar(board, pos.x - 1, pos.y, '-', 'F', 'L', '.')
                && hasChar(board, pos.x, pos.y - 1, '|', '7', 'F', '.');
        case 'L' -> isBlocked(board, pos.x, pos.y + 1, '-', '7', 'F', '.')
                && isBlocked(board, pos.x - 1, pos.y, '|', 'J', '7', '.')
                && hasChar(board, pos.x + 1, pos.y, '-', '7', 'J', '.')
                && hasChar(board, pos.x, pos.y - 1, '|', '7', 'F', '.');
        default -> throw new IllegalStateException(String.format("Invalid char %s at pos %d,%d", board[pos.x][pos.x], pos.x, pos.y));
    };
}

private long part1(char[][] board) {
    addCircuits(board);
    printBoard(board);
    return calculateCost(board);
}

private static void printBoard(char[][] board) {
    for (char[] chars : board) {
        System.out.println(new String(chars));
    }
}

private static long calculateCost(char[][] board) {
    long cost = 0;
    for (int y = 0; y < board.length; ++y) {
        for (int x = 0; x < board.length; ++x) {
            var c = COST.get(board[y][x]);
            if (c != null) {
                cost += c * (1 + x * 1000 + y);
            }
        }
    }
    return cost;
}

private void addCircuits(char[][] board) {
    int maxY = board.length - 1;
    int maxX = board[0].length - 1;
    if (board[0][0] == '.') {
        board[0][0] = 'F';
    }
    if (board[0][maxX] == '.') {
        board[0][maxX] = '7';
    }
    if (board[maxY][0] == '.') {
        board[maxY][0] = 'L';
    }
    if (board[maxY][maxX] == '.') {
        board[maxY][maxX] = 'J';
    }
    while (true) {
        boolean added = false;
        for (int y = 0; y <= maxY; ++y) {
            for (int x = 0; x <= maxX; ++x) {
                if (board[y][x] == '.') {
                    if (hasChar(board, x, y - 1, '|', 'F', '7') && hasChar(board, x, y + 1, '|', 'L', 'J')) {
                        board[y][x] = '|';
                        added = true;
                    } else if (hasChar(board, x - 1, y, '-', 'F', 'L') && hasChar(board, x + 1, y, '-', '7', 'J')) {
                        board[y][x] = '-';
                        added = true;
                    } else if (hasChar(board, x + 1, y, '-', '7', 'J') && hasChar(board, x, y + 1, '|', 'L', 'J')) {
                        board[y][x] = 'F';
                        added = true;
                    } else if (hasChar(board, x - 1, y, '-', 'F', 'L') && hasChar(board, x, y + 1, '|', 'L', 'J')) {
                        board[y][x] = '7';
                        added = true;
                    } else if (hasChar(board, x + 1, y, '-', '7', 'J') && hasChar(board, x, y - 1, '|', 'F', '7')) {
                        board[y][x] = 'L';
                        added = true;
                    } else if (hasChar(board, x - 1, y, '-', 'F', 'L') && hasChar(board, x, y - 1, '|', 'F', '7')) {
                        board[y][x] = 'J';
                        added = true;
                    } else if (isBlocked(board, x + 1, y, '|', 'F', 'L') && isBlocked(board, x - 1, y, '|', '7', 'J')) {
                        board[y][x] = '|';
                        added = true;
                    } else if (isBlocked(board, x, y + 1, '-', 'F', '7') && isBlocked(board, x, y - 1, '-', 'J', 'L')) {
                        board[y][x] = '-';
                        added = true;
                    } else if (isBlocked(board, x - 1, y, '|', 'J', '7') && isBlocked(board, x, y - 1, '-', 'J', 'L')) {
                        board[y][x] = 'F';
                        added = true;
                    } else if (isBlocked(board, x + 1, y, '|', 'F', 'L') && isBlocked(board, x, y - 1, '-', 'J', 'L')) {
                        board[y][x] = '7';
                        added = true;
                    } else if (isBlocked(board, x - 1, y, '|', 'J', '7') && isBlocked(board, x, y + 1, '-', 'F', '7')) {
                        board[y][x] = 'L';
                        added = true;
                    } else if (isBlocked(board, x + 1, y, '|', 'F', 'L') && isBlocked(board, x, y + 1, '-', 'F', '7')) {
                        board[y][x] = 'J';
                        added = true;
                    }
                }
            }
        }
        if (!added) {
            break;
        }
    }
}

private boolean isBlocked(char[][] board, int x, int y, char... toCheck) {
    if (y < 0 || y >= board.length || x < 0 || x >= board[y].length) {
        return true;
    }
    if (board[y][x] == '#') {
        return true;
    }
    return isChar(x, toCheck, board[y]);
}

private boolean hasChar(char[][] board, int x, int y, char... toCheck) {
    if (y < 0 || y >= board.length || x < 0 || x >= board[y].length) {
        return false;
    }
    return isChar(x, toCheck, board[y]);
}

private static boolean isChar(int x, char[] toCheck, char[] board) {
    var c = board[x];
    for (char c1 : toCheck) {
        if (c1 == c) {
            return true;
        }
    }
    return false;
}
