package model;

public class Player {
    private String username;
    private int skor;
    private int count;

    public Player(String username, int skor, int count) {
        this.username = username;
        this.skor = skor;
        this.count = count;
    }

    // Getters
    public String getUsername() {
        return username;
    }

    public int getSkor() {
        return skor;
    }

    public int getCount() {
        return count;
    }

    // Setters
    public void setSkor(int skor) {
        this.skor = skor;
    }

    public void setCount(int count) {
        this.count = count;
    }
}
