package systemDesign.Singleton;

public class ThreadSafeSingleton {
    private static ThreadSafeSingleton instance;

    private ThreadSafeSingleton(){
        System.out.println(" ThreadSafe SingleTon created");
    }

    public static synchronized ThreadSafeSingleton getThreadSafeInstance(){
        if(instance == null){
            instance = new ThreadSafeSingleton();
        }
        return instance;
    }
}
