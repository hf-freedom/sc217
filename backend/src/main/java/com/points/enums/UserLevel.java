package com.points.enums;

public enum UserLevel {
    BRONZE(0, 0),
    SILVER(1, 100),
    GOLD(2, 500),
    PLATINUM(3, 1000),
    DIAMOND(4, 2000);

    private final int level;
    private final int threshold;

    UserLevel(int level, int threshold) {
        this.level = level;
        this.threshold = threshold;
    }

    public int getLevel() {
        return level;
    }

    public int getThreshold() {
        return threshold;
    }

    public static UserLevel getLevelByPoints(int totalPoints) {
        UserLevel[] levels = values();
        for (int i = levels.length - 1; i >= 0; i--) {
            if (totalPoints >= levels[i].getThreshold()) {
                return levels[i];
            }
        }
        return BRONZE;
    }
}
