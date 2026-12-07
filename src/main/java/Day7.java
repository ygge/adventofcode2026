import util.Pos;
import util.Util;

public static final String SHOVEL = "SHOVEL";

void main() {
    var input = Util.readStrings();
    //Util.submitPart1(part1(input));
    Util.submitPart2(part2(input));
}

private String part2(List<String> input) {
    var seen = new HashMap<String, Pos>();
    while (true) {
        int size = seen.size();
        for (String row : input) {
            calc(row, seen);
        }
        var shovel = seen.get("X");
        if (shovel != null) {
            return String.format("%d,%d", shovel.x, shovel.y);
        }
        if (size == seen.size()) {
            break;
        }
    }
    throw new IllegalStateException("X not found");
}

private String part1(List<String> input) {
    var seen = new HashMap<String, Pos>();
    while (true) {
        for (String row : input) {
            var a = row.substring(0, row.indexOf(' '));
            if (!seen.containsKey(a)) {
                calc(row, seen);
            }
        }
        var shovel = seen.get(SHOVEL);
        if (shovel != null) {
            return String.format("%d,%d", shovel.x, shovel.y);
        }
    }
}

private void calc(String row, HashMap<String, Pos> seen) {
    int index = row.indexOf(' ');
    var key = row.substring(0, index);
    var rest = row.substring(index + 1);
    var split = rest.split(" ");
    if (split[0].equals("is") && split[1].equals("at")) {
        var s = split[2].split(",");
        seen.put(key, new Pos(Integer.parseInt(s[0]), Integer.parseInt(s[1])));
    } else if (split[0].equals("is") && split[2].equals("from")) {
        var a = seen.get(split[3]);
        if (a != null) {
            var s = split[1].split(",");
            seen.put(key, new Pos(a.x + Integer.parseInt(s[0]), a.y + Integer.parseInt(s[1])));
        }
        var b = seen.get(key);
        if (b != null) {
            var s = split[1].split(",");
            seen.put(split[3], new Pos(b.x - Integer.parseInt(s[0]), b.y - Integer.parseInt(s[1])));
        }
    } else if (split[0].equals("is") && split[1].equals("between")) {
        var a = seen.get(split[2]);
        var b = seen.get(split[4]);
        var c = seen.get(key);
        if (a != null && b != null) {
            seen.put(key, new Pos((a.x + b.x) / 2, (a.y + b.y) / 2));
        } else if (a != null && c != null) {
            seen.put(split[4], new Pos(a.x + 2 * (c.x - a.x), a.y + 2 * (c.y - a.y)));
        } else if (b != null && c != null) {
            seen.put(split[2], new Pos(b.x - 2 * (c.x - b.x), b.y - 2 * (c.y - b.y)));
        }
    }
}
