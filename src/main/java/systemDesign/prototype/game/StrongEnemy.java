package systemDesign.prototype.game;

import java.util.ArrayList;
import java.util.List;

public class StrongEnemy implements EnemyPrototype{

    private String type;
    private int health;
    private double speed;
    private  boolean armored;
    private String weapon;
    private List<String> inventory;
    public StrongEnemy(String type , int health, double speed, boolean armored,
                       String weapon, List<String> inventory){
        this.type = type;
        this.health = health;
        this.speed = speed;
        this.armored = armored;
        this.weapon = weapon;
        this.inventory = new ArrayList<>(inventory);
    }
    @Override
    public StrongEnemy clone() {
        return new StrongEnemy(type, health, speed, armored, weapon, new ArrayList<>(inventory));
    }

    public void setHealth(int health){
        this.health = health;
    }
    public void addItem(String item){
        inventory.add(item);
    }

    public void printStats() {
        System.out.println(type + " [Health: " + health +
                ", Speed: " + speed + ", Armored: " + armored +
                ", Weapon: " + weapon + ", Inventory: " + inventory + "]");
    }

}
