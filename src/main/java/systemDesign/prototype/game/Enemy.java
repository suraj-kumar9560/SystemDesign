package systemDesign.prototype.game;

public class Enemy implements EnemyPrototype{
    private String type;
    private int health;
    private double speed;
    private boolean armored;
    private String weapon;


    public Enemy(String type, int health, double speed,
                 boolean armored, String weapon){
        this.type = type;
        this.health = health;
        this.speed = speed;
        this.armored = armored;
        this.weapon = weapon;

    }
    public void setHealth(int health){
        this.health = health;
    }
    @Override
    public Enemy clone(){
        return  new Enemy(type, health, speed, armored, weapon);
    }

    public void printStates(){
        System.out.println(
                type + " Health: " + health +
                        ", Speed: " + speed+
                        ", Armored "+ armored+
                        ", Weapon "+ weapon
        );
    }
}

/*

Key Points:
The clone() method creates a new instance using the copy constructor pattern, passing its own fields as arguments
This is a shallow clone: all fields here are primitives or immutable (strings), so shallow is sufficient
The clone is a completely independent object. Calling setHealth() on the clone does not affect the original
But what happens when we add a mutable reference field? That is where shallow cloning breaks.

*/
