import util.Util;

public class Day3 {

    public static void main(String[] args) {
        var input = Util.readBoard();
        Util.submitPart1(part1(input));
        Util.submitPart2(part2(input));
    }

    private static int part2(char[][] board) {
        int count = 0;
        for (int y = 0; y < board.length; ++y) {
            for (int x = 0; x < board[y].length; ++x) {
                if (board[y][x] == '#') {
                    for (int d = 1; y+d < board.length && x+d < board[y].length; ++d) {
                        if (board[y+d][x] == '#' && board[y][x+d] == '#' && board[y+d][x+d] == '#') {
                            ++count;
                        }
                        for (int dd = 1; ; ++dd) {
                            if (y+d+dd < board.length && x-dd >= 0) {
                                if (board[y+d][x-dd] == '#' && board[y+dd][x+d] == '#' && board[y+d+dd][x+d-dd] == '#') {
                                    ++count;
                                }
                            } else {
                                break;
                            }
                        }
                    }
                }
            }
        }
        return count;
    }

    private static int part1(char[][] board) {
        int count = 0;
        for (int y = 0; y < board.length; ++y) {
            for (int x = 0; x < board[y].length; ++x) {
                if (board[y][x] == '#') {
                    for (int d = 1; y+d < board.length && x+d < board[y].length; ++d) {
                        if (board[y+d][x] == '#' && board[y][x+d] == '#' && board[y+d][x+d] == '#') {
                            ++count;
                        }
                    }
                }
            }
        }
        return count;
    }
}
