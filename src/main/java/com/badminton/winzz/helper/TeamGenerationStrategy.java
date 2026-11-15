package com.badminton.winzz.helper;

import com.badminton.winzz.models.TournamentFormat;
import com.badminton.winzz.models.Users;

import java.util.List;


public interface TeamGenerationStrategy {

    List<List<Users>> generateTeams(List<Users> players, TournamentFormat format);
}
