package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        var blocked = new boolean[WIDTH][HEIGHT];
        for (var unit : existingUnitList) {
            if (unit.isAlive() && unit != attackUnit && unit != targetUnit) {
                blocked[unit.getxCoordinate()][unit.getyCoordinate()] = true;
            }
        }
        var start = new Edge(attackUnit.getxCoordinate(), attackUnit.getyCoordinate());
        var end = new Edge(targetUnit.getxCoordinate(), targetUnit.getyCoordinate());
        var direct = getDirectPath(start, end, blocked);
        if (!direct.isEmpty()) {
            return direct;
        }

        return findPath(start, end, blocked);
    }

    private List<Edge> getDirectPath(Edge start, Edge end, boolean[][] blocked) {
        var path = new ArrayList<Edge>();
        path.add(start);
        var x = start.getX();
        var y = start.getY();
        while (x != end.getX() || y != end.getY()) {
            x += Integer.compare(end.getX(), x);
            y += Integer.compare(end.getY(), y);
            if (blocked[x][y]) {
                return List.of();
            }
            path.add(new Edge(x, y));
        }

        return path;
    }

    private List<Edge> findPath(Edge start, Edge end, boolean[][] blocked) {
        var previous = new Edge[WIDTH][HEIGHT];
        var queue = new ArrayDeque<Edge>();
        queue.add(start);
        blocked[start.getX()][start.getY()] = true;
        while (!queue.isEmpty()) {
            var cell = queue.remove();
            for (var x = cell.getX() - 1; x <= cell.getX() + 1; x++) {
                for (var y = cell.getY() - 1; y <= cell.getY() + 1; y++) {
                    if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT || blocked[x][y]) {
                        continue;
                    }
                    previous[x][y] = cell;
                    if (x == end.getX() && y == end.getY()) {
                        return getPath(end, previous);
                    }
                    blocked[x][y] = true;
                    queue.add(new Edge(x, y));
                }
            }
        }

        return List.of();
    }

    private List<Edge> getPath(Edge cell, Edge[][] previous) {
        var path = new ArrayList<Edge>();
        while (cell != null) {
            path.add(cell);
            cell = previous[cell.getX()][cell.getY()];
        }
        Collections.reverse(path);

        return path;
    }
}
