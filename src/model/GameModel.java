package model;

public class GameModel {
    private boolean gameStarted;
    private int score;
    private String playerName;
    private String difficulty;
    
    public GameModel() {
        this.gameStarted = false;
        this.score = 0;
        this.playerName = "";
        this.difficulty = "Medium"; 
    }
    
    public void startGame() {
        this.gameStarted = true;
        this.score = 0;
    }
    
    public void endGame() {
        this.gameStarted = false;
    }
    
    public boolean isGameStarted() {
        return gameStarted;
    }
    
    public int getScore() {
        return score;
    }
    
    public void incrementScore(int points) {
        this.score += points;
    }
    
    public String getPlayerName() {
        return playerName;
    }
    
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }
    
    public String getDifficulty() {
        return difficulty;
    }
    
    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }
    
    public int getRequiredConsecutiveMonths() {
        switch (difficulty) {
            case "Easy":
                return 3;
            case "Medium":
                return 6;
            case "Hard":
                return 12;
            default:
                return 6; 
        }
    }
} 