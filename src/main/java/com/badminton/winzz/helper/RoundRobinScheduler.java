package com.badminton.winzz.helper;

import com.badminton.winzz.models.MatchPairing;
import com.badminton.winzz.models.Team;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RoundRobinScheduler {

    public List<MatchPairing> schedule(List<Team> teams) {

        List<MatchPairing> pairings = new ArrayList<>();

        List<Team> circle = new ArrayList<>(teams);      // copy, never change the caller's list
        if (circle.size() % 2 != 0) {
            circle.add(null);                            // null = "bye": that team rests this round
        }

        int size = circle.size();
        int rounds = size - 1;

        for (int round = 1; round <= rounds; round++) {

            // pair the first with the last, second with second-last, and so on
            for (int i = 0; i < size / 2; i++) {
                Team first = circle.get(i);
                Team second = circle.get(size - 1 - i);
                if (first != null && second != null) {   // skip the pairing that includes the bye
                    pairings.add(new MatchPairing(round, first, second));
                }
            }

            // rotate: position 0 stays, the last team moves to position 1
            Team last = circle.remove(size - 1);
            circle.add(1, last);
        }

        return pairings;
    }
}
