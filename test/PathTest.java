import com.battle.heroes.army.Unit;
import programs.UnitTargetPathFinderImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PathTest {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    private static Unit unit(int x, int y) {
        return ArmyTest.unit("A", 1, 1, 1, x, y);
    }

    private static void check(Unit start, Unit end, List<Unit> units, int length) {
        var path = new UnitTargetPathFinderImpl().getTargetPath(start, end, units);
        assert path.size() == length + 1;
        if (path.isEmpty()) {
            return;
        }
        var x = start.getxCoordinate();
        var y = start.getyCoordinate();
        assert path.get(0).getX() == x && path.get(0).getY() == y;
        for (var edge : path) {
            assert Math.abs(x - edge.getX()) <= 1 && Math.abs(y - edge.getY()) <= 1;
            x = edge.getX();
            y = edge.getY();
            assert x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
            for (var other : units) {
                if (other != start && other != end && other.isAlive()) {
                    assert x != other.getxCoordinate() || y != other.getyCoordinate();
                }
            }
        }
        assert x == end.getxCoordinate() && y == end.getyCoordinate();
    }

    private static int distance(boolean[][] blocked) {
        var reached = new boolean[WIDTH][HEIGHT];
        reached[0][0] = true;
        for (var step = 1; step < WIDTH * HEIGHT; step++) {
            var next = new boolean[WIDTH][HEIGHT];
            var changed = false;
            for (var x = 0; x < WIDTH; x++) {
                for (var y = 0; y < HEIGHT; y++) {
                    if (!reached[x][y]) {
                        continue;
                    }
                    for (var i = Math.max(0, x - 1); i <= Math.min(WIDTH - 1, x + 1); i++) {
                        for (var j = Math.max(0, y - 1); j <= Math.min(HEIGHT - 1, y + 1); j++) {
                            if (!blocked[i][j]) {
                                next[i][j] = true;
                                changed |= !reached[i][j];
                            }
                        }
                    }
                }
            }
            if (next[WIDTH - 1][HEIGHT - 1]) {
                return step;
            }
            if (!changed) {
                return -1;
            }
            reached = next;
        }

        return -1;
    }

    public static void main(String[] args) {
        var start = unit(0, 0);
        var end = unit(26, 20);
        check(start, start, List.of(start), 0);
        check(start, end, List.of(start, end), 26);
        check(unit(1, 2), start, List.of(), 2);
        var wall = new ArrayList<Unit>();
        for (var y = 0; y < HEIGHT; y++) {
            wall.add(unit(1, y));
        }
        check(start, end, wall, -1);
        wall.get(20).setAlive(false);
        check(start, end, wall, 45);
        var random = new Random(17);
        for (var test = 0; test < 300; test++) {
            var units = new ArrayList<>(List.of(start, end));
            var blocked = new boolean[WIDTH][HEIGHT];
            for (var x = 0; x < WIDTH; x++) {
                for (var y = 0; y < HEIGHT; y++) {
                    if ((x == 0 && y == 0) || (x == 26 && y == 20)) {
                        continue;
                    }
                    if (random.nextInt(100) < test % 80) {
                        blocked[x][y] = true;
                        units.add(unit(x, y));
                    }
                }
            }
            check(start, end, units, distance(blocked));
        }

        System.out.println("Paths passed");
    }
}
