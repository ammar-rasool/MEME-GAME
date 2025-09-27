public class LevelManager {
    private int currentLevel = 1;
    private final int maxLevel = 5;

    public int getCurrentLevel() {
        return currentLevel;
    }

    public void nextLevel() {
        if (currentLevel < maxLevel) {
            currentLevel++;
        }
    }

    public boolean isLastLevel() {
        return currentLevel == maxLevel;
    }

    public void reset() {
        currentLevel = 1;
    }
}
