package systemDesign.prototype.game;

import java.util.ArrayList;
import java.util.List;

public class Main {


    public static void main(String[] args) {
        Enemy e1 = new Enemy(
                "Flying",90,45.5,true,"Gun"
        );
        e1.printStates();
        Enemy e2 = e1.clone();
        e2.setHealth(80);
        e2.printStates();

        //
        EnemyRegistry registry = new EnemyRegistry();

        registry.register("Flying", new StrongEnemy("FlyingEnemy",100,12.0,false, "laser", new ArrayList<>(List.of("Speed boost","PowerFull"))));
        registry.register("armored", new StrongEnemy("ArmoredEnemy", 300, 6.0, true,
                "Cannon", new ArrayList<>(List.of("Shield", "Helmet"))));

        StrongEnemy strongEnemy1 = registry.get("Flying");
        StrongEnemy strongEnemy2 = registry.get("Flying");
        strongEnemy2.setHealth(90);
        strongEnemy2.addItem("Smoke Bomp");

        strongEnemy1.printStats();
        strongEnemy2.printStats();


    }
}
