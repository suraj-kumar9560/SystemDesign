package systemDesign.Singleton;

public class LazySingleton {
    private static LazySingleton instane;

    private LazySingleton(){
        System.out.println(" Lazy Singleton is created ");
    }

   public static LazySingleton getInstane(){
        if(instane == null){
            instane= new LazySingleton();
        }
        return instane;
    }

}
