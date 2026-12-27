package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        var front = new Unit[21];
        for (var row : unitsByRow) {
            for (var unit : row) {
                if (unit == null || !unit.isAlive()) {
                    continue;
                }
                var y = unit.getyCoordinate();
                var current = front[y];
                if (current == null || isCloser(unit, current, isLeftArmyTarget)) {
                    front[y] = unit;
                }
            }
        }
        var targets = new ArrayList<Unit>();
        for (var unit : front) {
            if (unit != null) {
                targets.add(unit);
            }
        }

        return targets;
    }

    private boolean isCloser(Unit unit, Unit current, boolean isLeftArmyTarget) {
        return isLeftArmyTarget ? unit.getxCoordinate() > current.getxCoordinate()
                : unit.getxCoordinate() < current.getxCoordinate();
    }
}
