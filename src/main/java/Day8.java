import util.Util;

void main() {
    var input = Util.readStrings();
    Util.submitPart1(part1(input));
    Util.submitPart2(part2(input));
}

private String part2(List<String> input) {
    var seed = input.get(0).substring(6);
    var start = Long.parseLong(input.get(1).substring(16)) + 100_000_000_000_000L;
    var length = Integer.parseInt(input.get(2).substring(17));

    var sb = new StringBuilder();
    for (int i = 0; i < length; ++i) {
        long goal = start + i;
        long seedLength = seed.length();
        while (goal > seedLength) {
            long n = 1;
            while (seedLength + n * (n + 1) / 2 < goal) {
                n++;
            }
            long b = seedLength + n * (n - 1) / 2;
            goal = 2 * n + b - goal;
        }
        sb.append(seed.charAt((int)goal - 1));
    }
    return sb.toString();
}

private String part1(List<String> input) {
    var seed = input.get(0).substring(6);
    var start = Integer.parseInt(input.get(1).substring(16));
    var length = Integer.parseInt(input.get(2).substring(17));

    int i = 1;
    var sb = new StringBuilder(seed);
    while (sb.length() < start + length) {
        var delta = sb.substring(i-1, i-1+i);
        for (int j = delta.length() - 1; j >= 0; --j) {
            sb.append(delta.charAt(j));
        }
        ++i;
    }
    return sb.substring(start - 1, start - 1 + length);
}
