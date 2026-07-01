package com.example.b2b;

public class Developer {
    private String id, name, skills, rate, github, description;
    private double rating;
    private boolean verified;

    public Developer(String id, String name, String skills, String rate,
                     String github, String description, double rating, boolean verified) {
        this.id = id;
        this.name = name;
        this.skills = skills;
        this.rate = rate;
        this.github = github;
        this.description = description;
        this.rating = rating;
        this.verified = verified;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSkills() { return skills; }
    public String getRate() { return rate; }
    public String getGithub() { return github; }
    public String getDescription() { return description; }
    public double getRating() { return rating; }
    public boolean isVerified() { return verified; }
}