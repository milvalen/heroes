package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        var player = new ArrayList<>(playerArmy.getUnits());
        var computer = new ArrayList<>(computerArmy.getUnits());
        while (true) {
            player.removeIf(unit -> !unit.isAlive());
            computer.removeIf(unit -> !unit.isAlive());
            if (player.isEmpty() || computer.isEmpty()) {
                return;
            }
            var order = Comparator.comparingInt(Unit::getBaseAttack).reversed();
            player.sort(order);
            computer.sort(order);
            if (!playRound(player, computer)) {
                return;
            }
        }
    }

    private boolean playRound(List<Unit> player, List<Unit> computer) throws InterruptedException {
        var turns = List.of(new ArrayDeque<>(player), new ArrayDeque<>(computer));
        var alive = new int[]{player.size(), computer.size()};
        var side = player.get(0).getBaseAttack() >= computer.get(0).getBaseAttack() ? 0 : 1;
        var attacked = false;
        while (alive[0] > 0 && alive[1] > 0) {
            var unit = nextUnit(turns.get(side));
            if (unit == null) {
                side = 1 - side;
                unit = nextUnit(turns.get(side));
            }
            if (unit == null) {
                break;
            }
            var target = unit.getProgram().attack();
            if (target != null) {
                attacked = true;
                if (!target.isAlive()) {
                    alive[1 - side]--;
                }
                if (printBattleLog != null) {
                    printBattleLog.printBattleLog(unit, target);
                }
            }
            if (!unit.isAlive()) {
                alive[side]--;
            }
            side = 1 - side;
        }

        return attacked;
    }

    private Unit nextUnit(ArrayDeque<Unit> queue) {
        while (!queue.isEmpty()) {
            var unit = queue.remove();
            if (unit.isAlive()) {
                return unit;
            }
        }

        return null;
    }
}
