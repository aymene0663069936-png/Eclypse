package com.eclypse.eclypse_game.dto;

public class LeaderboardDTO {

    private Long id;
    private String username;
    private int scoreTotal;
    private String tier;
    private int rang;

    public LeaderboardDTO() {
    }

    public LeaderboardDTO(Long id, String username, int scoreTotal, String tier, int rang) {
        this.id = id;
        this.username = username;
        this.scoreTotal = scoreTotal;
        this.tier = tier;
        this.rang = rang;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getScoreTotal() {
        return scoreTotal;
    }

    public void setScoreTotal(int scoreTotal) {
        this.scoreTotal = scoreTotal;
    }

    public String getTier() {
        return tier;
    }

    public void setTier(String tier) {
        this.tier = tier;
    }

    public int getRang() {
        return rang;
    }

    public void setRang(int rang) {
        this.rang = rang;
    }
}