package systemDesign.Singleton;

public class DoubleCheckedSingleton {
    private static DoubleCheckedSingleton instane;

    private DoubleCheckedSingleton(){
        System.out.println("DoubleCheckedSinglon is Create");
    }

    public static DoubleCheckedSingleton getDoubleCheckedInstance(){
        if(instane == null){
            synchronized (DoubleCheckedSingleton.class){
                if(instane == null){
                    instane = new DoubleCheckedSingleton();
                }
            }
        }
        return instane;
    }
}
