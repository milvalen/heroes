import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.Program;
import programs.SimulateBattleImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class BattleTest {
    private static final List<String> turns = new ArrayList<>();
    private static final List<String> hits = new ArrayList<>();

    private static void setAction(Unit actor, Supplier<Unit> action) {
        actor.setProgram(new Program(actor, null, null, null) {
            @Override
            public Unit attack() {
                turns.add(actor.getName());

                return action.get();
            }
        });
    }

    private static Unit hit(Unit target) {
        target.setHealth(target.getHealth() - 1);
        target.setAlive(target.getHealth() > 0);

        return target;
    }

    private static void fight(List<Unit> player, List<Unit> computer) throws Exception {
        turns.clear();
        hits.clear();
        var battle = new SimulateBattleImpl();
        var field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(battle, (PrintBattleLog)(unit, target) -> hits.add(unit.getName()));
        battle.simulate(new Army(player), new Army(computer));
    }

    public static void main(String[] args) throws Exception {
        var a = ArmyTest.unit("A", 2, 5, 1, 0, 0);
        var b = ArmyTest.unit("B", 1, 3, 1, 0, 1);
        var c = ArmyTest.unit("C", 1, 4, 1, 1, 0);
        var d = ArmyTest.unit("D", 1, 2, 1, 1, 1);
        setAction(a, () -> null);
        setAction(b, () -> null);
        setAction(c, () -> null);
        setAction(d, () -> null);
        fight(List.of(), List.of(a));
        assert turns.isEmpty();
        fight(List.of(b, a), List.of(c));
        assert turns.equals(List.of("A", "C", "B")) && hits.isEmpty();
        setAction(a, () -> hit(c));
        setAction(d, () -> hit(a));
        setAction(b, () -> hit(d));
        fight(List.of(b, a), List.of(d, c));
        assert hits.equals(List.of("A", "D", "B"));
        assert turns.equals(hits) && !c.isAlive() && !d.isAlive();
        setAction(a, () -> {
            a.setAlive(false);

            return hit(b);
        });
        fight(List.of(b), List.of(a));
        assert !a.isAlive() && !b.isAlive() && turns.equals(List.of("A"));
        var x = ArmyTest.unit("X", 3, 2, 1, 0, 0);
        var y = ArmyTest.unit("Y", 3, 2, 1, 1, 0);
        setAction(x, () -> hit(y));
        setAction(y, () -> hit(x));
        fight(List.of(x), List.of(y));
        assert hits.equals(List.of("X", "Y", "X", "Y", "X"));
        var first = ArmyTest.unit("First", 1, 5, 1, 0, 0);
        var second = ArmyTest.unit("Second", 1, 1, 1, 0, 1);
        var enemy = ArmyTest.unit("Enemy", 3, 3, 1, 1, 0);
        setAction(first, () -> hit(enemy));
        setAction(second, () -> hit(enemy));
        setAction(enemy, () -> {
            second.setBaseAttack(7);

            return null;
        });
        fight(List.of(first, second), List.of(enemy));
        assert turns.equals(List.of("First", "Enemy", "Second", "Second"));
        assert hits.equals(List.of("First", "Second", "Second"));
        var group = new ArrayList<Unit>();
        for (var i = 0; i < 20000; i++) {
            var unit = ArmyTest.unit("U", 1, i % 17, 1, 0, 0);
            setAction(unit, () -> null);
            group.add(unit);
        }
        setAction(x, () -> null);
        fight(group, List.of(x));
        assert turns.size() == 20001;

        System.out.println("Battle passed");
    }
}
