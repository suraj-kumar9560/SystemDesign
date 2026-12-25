package systemDesign.prototype.game;

public interface EnemyPrototype {
    EnemyPrototype clone();
}

/*

The interface declares a single clone() method. Every cloneable object must implement it.

The interface is minimal by design. It says nothing about what fields exist, what types are involved, or how cloning should be performed.
 That is the concrete class's responsibility.

*/
