import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.computer.ComputerKnightProgram;
import com.battle.heroes.army.programs.user.UserArcherProgram;
import com.battle.heroes.loader.ClassLoader;
import com.battle.heroes.util.GameSpeedUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GameTest {
    public static void main(String[] args) throws Exception {
        var generator = ClassLoader.getGeneratePreset();
        var finder = ClassLoader.getSuitableForAttackUnitsFinder();
        var paths = ClassLoader.getUnitTargetPathFinder();
        var battle = ClassLoader.getSimulateBattle();
        var knight = new Unit("Knight", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 0, 0);
        var archer = new Unit("Archer", "Archer", 9, 2, 20, "Ranged", Map.of(), Map.of(), 26, 0);
        var computer = generator.generate(List.of(knight), 50);
        var player = new Army(List.of(archer));
        var speed = new GameSpeedUtil(0);
        var attacker = computer.getUnits().get(0);
        attacker.setProgram(new ComputerKnightProgram(attacker, computer, player, speed, finder, paths));
        archer.setProgram(new UserArcherProgram(archer, player, computer, speed));
        var log = new ArrayList<Unit>();
        var field = battle.getClass().getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(battle, (PrintBattleLog)(unit, target) -> log.add(unit));
        battle.simulate(player, computer);
        assert log.equals(List.of(attacker, archer, attacker));
        assert !archer.isAlive() && attacker.getHealth() == 28;
        assert attacker.getxCoordinate() == 2;

        System.out.println("Game loader and combat passed");
    }
}
