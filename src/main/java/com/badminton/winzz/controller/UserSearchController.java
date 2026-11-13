package com.badminton.winzz.controller;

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

@RestController
@RequestMapping("api/users")
public class UserSearchController {

    @Autowired
    private CustomerUserDetailsServiceRepository customerUserDetailsServiceRepository;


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
