package systemDesign.prototype.game;

import java.util.HashMap;
import java.util.Map;

public class EnemyRegistry {
    private Map<String , StrongEnemy> prototypes = new HashMap<>();

    public void register(String key, StrongEnemy protype){
        prototypes.put(key, protype);
    }

    public StrongEnemy get(String key){
        StrongEnemy prototype = prototypes.get(key);
        if(prototype==null){
            throw new IllegalArgumentException("No prottype regstered for: "+key);
        }
        return prototype.clone();
    }
}
