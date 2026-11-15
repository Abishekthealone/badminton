package com.badminton.winzz.helper;

import com.badminton.winzz.models.TournamentFormat;
import com.badminton.winzz.models.Users;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class SkillBalancedTeamGenerator implements TeamGenerationStrategy {
    @Override
    public List<List<Users>> generateTeams(List<Users> players, TournamentFormat format) {

        List<List<Users>> teams = new ArrayList<>();

        // Copy the list so we never change the caller's list
        List<Users> pool = new ArrayList<>(players);
        Collections.shuffle(pool);              // random order, so equal-skill players mix differently each time

        if (format == TournamentFormat.SINGLES) {
            for (Users player : pool) {
                List<Users> team = new ArrayList<>();
                team.add(player);
                teams.add(team);
            }
            return teams;
        }

        // DOUBLES: strongest first. The sort is stable, so ties keep their shuffled order.
        pool.sort((a, b) -> SkillLevels.score(b.getLevel()) - SkillLevels.score(a.getLevel()));

        int left = 0;                           // strongest remaining
        int right = pool.size() - 1;            // weakest remaining
        while (left < right) {
            List<Users> team = new ArrayList<>();
            team.add(pool.get(left));
            team.add(pool.get(right));
            teams.add(team);
            left++;
            right--;
        }

        Collections.shuffle(teams);             // so "Team 1" is not always the same strength
        return teams;


    }
    }