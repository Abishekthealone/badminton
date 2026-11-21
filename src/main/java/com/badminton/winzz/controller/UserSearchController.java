package com.badminton.winzz.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.badminton.winzz.dto.UserSearchResult;
import com.badminton.winzz.exeception.BusinessRuleException;
import com.badminton.winzz.models.Users;
import com.badminton.winzz.repository.CustomerUserDetailsServiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@Tag(name = "2. Users", description = "Sign up and user profile")
@RestController
@RequestMapping("api/users")
public class UserSearchController {

    @Autowired
    private CustomerUserDetailsServiceRepository customerUserDetailsServiceRepository;


    @Operation(summary = "Search players", description = "Searches username, first name and last name (case-insensitive). Minimum 2 characters, maximum 20 results.")
    @GetMapping("/search")
    public List<UserSearchResult> search(@RequestParam String query){

        System.out.println("query "+query);

        String text =query.trim();
        if(text.length()<2){
            throw new BusinessRuleException("Search text must be at least 2 characters");

        }
        List<Users> users = customerUserDetailsServiceRepository.search(text, PageRequest.of(0, 20));

        List<UserSearchResult> results=new ArrayList<>();

        for(Users u:users){

            UserSearchResult r=new UserSearchResult();

            r.setId(u.getId());
            r.setUsername(u.getUsername());
            r.setFirstName(u.getFirstName());
            r.setLastName(u.getLastName());
            r.setLevel(u.getLevel());

            results.add(r);
        }

        return results;

    }
}
