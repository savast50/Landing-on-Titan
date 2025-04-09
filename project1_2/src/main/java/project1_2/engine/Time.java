package project1_2.engine;

public class Time {
    private static long lastTime = System.nanoTime();
    private static float deltaTime = 0;
    
    public static void update(){
        long currentTime = System.nanoTime();
        deltaTime = (currentTime - lastTime) / 1000000000.0f; // convert nanoseconds to seconds
        lastTime = currentTime;
    }
    public static float getDelta(){
        return deltaTime;
    }
}
