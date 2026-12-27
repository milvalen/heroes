import com.battle.heroes.army.Unit;
import programs.GeneratePresetImpl;
import programs.SuitableForAttackUnitsFinderImpl;

import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class ArmyTest {
    static Unit unit(String type, int health, int attack, int cost, int x, int y) {
        return new Unit(type, type, health, attack, cost, "Melee", Map.of(), Map.of(), x, y);
    }

    public static void main(String[] args) {
        var generator = new GeneratePresetImpl();
        var types = List.of(unit("A", 10, 4, 20, 0, 0), unit("B", 30, 8, 40, 0, 0),
                unit("C", 10, 9, 30, 0, 0), unit("D", 10, 5, 50, 0, 0));
        for (var budget = 0; budget <= 1600; budget++) {
            var army = generator.generate(types, budget);
            var cells = new HashSet<Integer>();
            var names = new HashSet<String>();
            var points = 0;
            for (var unit : army.getUnits()) {
                var x = unit.getxCoordinate();
                var y = unit.getyCoordinate();
                assert x >= 0 && x < 3 && y >= 0 && y < 21;
                assert cells.add(x * 21 + y);
                assert names.add(unit.getName());
                assert unit.isAlive() && !types.contains(unit);
                points += unit.getCost();
            }
            assert points == army.getPoints() && points <= budget;
            for (var type : types) {
                assert army.getUnits().stream().filter(u -> u.getUnitType().equals(type.getUnitType())).count() <= 11;
            }
        }
        var units = generator.generate(types, 1500).getUnits();
        assert units.get(0).getUnitType().equals("C");
        assert units.get(11).getUnitType().equals("B");
        assert units.size() == 43;
        assert generator.generate(List.of(), 50).getUnits().isEmpty();
        var gameTypes = List.of(unit("Knight", 30, 5, 50, 0, 0), unit("Swordsman", 20, 4, 40, 0, 0),
                unit("Pikeman", 15, 3, 30, 0, 0), unit("Archer", 10, 2, 20, 0, 0));
        var preset = generator.generate(gameTypes, 1500);
        assert preset.getPoints() == 1500 && preset.getUnits().size() == 42;
        var finder = new SuitableForAttackUnitsFinderImpl();
        var a = unit("A", 1, 1, 1, 0, 1);
        var b = unit("B", 1, 1, 1, 2, 1);
        var c = unit("C", 1, 1, 1, 2, 20);
        var rows = List.of(List.of(c, b), List.<Unit>of(), List.of(a));
        assert finder.getSuitableUnits(rows, true).equals(List.of(b, c));
        a.setxCoordinate(24);
        b.setxCoordinate(26);
        c.setxCoordinate(26);
        assert finder.getSuitableUnits(rows, false).equals(List.of(a, c));
        a.setAlive(false);
        assert finder.getSuitableUnits(rows, false).equals(List.of(b, c));
        assert finder.getSuitableUnits(List.of(List.of(a)), false).isEmpty();
        assert finder.getSuitableUnits(List.of(), true).isEmpty();

        System.out.println("Army and targets passed");
    }
}
