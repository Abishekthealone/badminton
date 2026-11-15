package com.badminton.winzz.helper;

import com.badminton.winzz.exeception.BusinessRuleException;
import org.springframework.stereotype.Component;

@Component
public class BadmintonScoreValidator {


    private static final int GAME_POINT = 21;
    private static final int CAP = 30;

    public void validate(int score1, int score2) {

        int winner = Math.max(score1, score2);
        int loser = Math.min(score1, score2);

        boolean valid;
        if (score1 == score2) {
            valid = false;                                  // no draws
        } else if (winner < GAME_POINT) {
            valid = false;                                  // nobody reached 21
        } else if (winner == GAME_POINT) {
            valid = loser <= GAME_POINT - 2;                // 21-0 up to 21-19
        } else if (winner < CAP) {
            valid = loser == winner - 2;                    // 22-20 up to 29-27
        } else if (winner == CAP) {
            valid = loser == CAP - 2 || loser == CAP - 1;   // 30-28 or 30-29
        } else {
            valid = false;                                  // above the cap
        }

        if (!valid) {
            throw new BusinessRuleException("Invalid badminton score " + score1 + "-" + score2
                    + ". A game is won at 21 with a 2-point lead (22-20, 23-21, ...), "
                    + "and the cap is 30 (30-28 or 30-29).");
        }
    }
}
