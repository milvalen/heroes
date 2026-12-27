package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int TYPE_LIMIT = 11;
    private static final int HEIGHT = 21;
    private static final int COLUMNS = 3;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        var types = new ArrayList<>(unitList);
        types.removeIf(unit -> unit.getCost() <= 0);
        types.sort(Comparator.comparingDouble((Unit unit) -> (double)unit.getBaseAttack() / unit.getCost())
                .thenComparingDouble(unit -> (double)unit.getHealth() / unit.getCost()).reversed());
        var units = new ArrayList<Unit>();
        var points = 0;
        for (var type : types) {
            var count = Math.min(TYPE_LIMIT, (maxPoints - points) / type.getCost());
            for (var i = 1; i <= count && units.size() < COLUMNS * HEIGHT; i++) {
                units.add(createUnit(type, i, units.size()));
                points += type.getCost();
            }
        }
        var army = new Army(units);
        army.setPoints(points);

        return army;
    }

    private Unit createUnit(Unit type, int number, int position) {
        var name = "%s %d".formatted(type.getUnitType(), number);
        var x = COLUMNS - 1 - position / HEIGHT;

        return new Unit(name, type.getUnitType(), type.getHealth(), type.getBaseAttack(),
                type.getCost(), type.getAttackType(), type.getAttackBonuses(),
                type.getDefenceBonuses(), x, position % HEIGHT);
    }
}
