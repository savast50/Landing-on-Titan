package project1_2.engine;

public class Time {
    private static long lastTime = System.nanoTime();
    private static long startTime = System.nanoTime();
    private static float deltaTime = 0;
    
    public static void update(){
        long currentTime = System.nanoTime();
        deltaTime = (currentTime - lastTime) / 1000000000.0f; // convert nanoseconds to seconds
        lastTime = currentTime;
    }
    public static float getDelta(){
        return deltaTime;
    }

    public static float getTime() {
        return (System.nanoTime() - startTime) / 1_000_000_000f;
    }
}
