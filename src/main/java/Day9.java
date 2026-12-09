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
    var board = new char[][] {
            "...#..".toCharArray(),
            "......".toCharArray(),
            "F...F.".toCharArray(),
            "L..7..".toCharArray(),
            "......".toCharArray(),
            "...#..".toCharArray()
    };
    //var board = Util.readBoard();
    Util.submitPart1(part1(board));
}

private long part1(char[][] board) {
    var added = new HashMap<Pos, Character>();
    int maxY = board.length - 1;
    int maxX = board[0].length - 1;
    if (board[0][0] == '.') {
        board[0][0] = 'F';
        added.put(new Pos(0, 0), 'F');
    }
    if (board[0][maxX] == '.') {
        board[0][maxX] = '7';
        added.put(new Pos(maxX, 0), '7');
    }
    if (board[maxY][0] == '.') {
        board[maxY][0] = 'L';
        added.put(new Pos(0, maxY), 'L');
    }
    if (board[maxY][maxX] == '.') {
        board[maxY][maxX] = 'J';
        added.put(new Pos(maxX, maxY), 'J');
    }
    while (true) {
        int size = added.size();
        for (int y = 0; y <= maxY; ++y) {
            for (int x = 0; x <= maxX; ++x) {
                if (board[y][x] == '.') {
                    if (hasChar(board, x, y - 1, '|', 'F', '7') && hasChar(board, x, y + 1, '|', 'L', 'J')) {
                        board[y][x] = '|';
                        added.put(new Pos(x, y), '|');
                    } else if (hasChar(board, x - 1, y, '-', 'F', 'L') && hasChar(board, x + 1, y, '-', '7', 'J')) {
                        board[y][x] = '-';
                        added.put(new Pos(x, y), '-');
                    } else if (hasChar(board, x + 1, y, '-', '7', 'J') && hasChar(board, x, y + 1, '|', 'L', 'J')) {
                        board[y][x] = 'F';
                        added.put(new Pos(x, y), 'F');
                    } else if (hasChar(board, x - 1, y, '-', 'F', 'L') && hasChar(board, x, y + 1, '|', 'L', 'J')) {
                        board[y][x] = '7';
                        added.put(new Pos(x, y), '7');
                    } else if (hasChar(board, x + 1, y, '-', '7', 'J') && hasChar(board, x, y - 1, '|', 'F', '7')) {
                        board[y][x] = 'F';
                        added.put(new Pos(x, y), 'F');
                    } else if (hasChar(board, x - 1, y, '-', 'F', 'L') && hasChar(board, x, y - 1, '|', 'F', '7')) {
                        board[y][x] = '7';
                        added.put(new Pos(x, y), '7');
                    }
                }
            }
        }
        if (size == added.size()) {
            break;
        }
    }
    for (char[] chars : board) {
        System.out.println(new String(chars));
    }
    long cost = 0;
    for (Map.Entry<Pos, Character> entry : added.entrySet()) {
        cost += COST.get(entry.getValue()) * (1 + entry.getKey().x * 1000 + entry.getKey().y);
    }
    return cost;
}

private boolean hasChar(char[][] board, int x, int y, char... toCheck) {
    if (y < 0 || y >= board.length || x < 0 || x >= board[y].length) {
        return false;
    }
    var c = board[y][x];
    for (char c1 : toCheck) {
        if (c1 == c) {
            return true;
        }
    }
    return false;
}
