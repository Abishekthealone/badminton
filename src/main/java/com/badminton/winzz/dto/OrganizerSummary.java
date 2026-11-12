package com.badminton.winzz.dto;

public class OrganizerSummary {

    private Long id;
    private String username;

    public OrganizerSummary(Long id, String username) {
        this.id = id;
        this.username = username;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }
}
