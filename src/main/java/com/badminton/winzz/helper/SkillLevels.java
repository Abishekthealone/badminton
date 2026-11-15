package com.badminton.winzz.helper;

public class SkillLevels {

    public static int score(String level) {
        if (level == null) {
            return 2;                                   
        }
        if (level.equalsIgnoreCase("Beginner")) {
            return 1;
        }
        if (level.equalsIgnoreCase("Advanced")) {
            return 3;
        }
        return 2;
    }
}
