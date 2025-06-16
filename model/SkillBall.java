package model;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.util.Random;

public class SkillBall extends GameObject {

    // Enum untuk mendefinisikan tipe bola
    public enum BallType {
        NORMAL,
        PENALTY,
        TIME_BONUS
    }

    private BallType type;
    private int score;
    private int velX;
    private Color color;
    private String displayText;

    public SkillBall(BallType type, int x, int y, int velX, int width, int height) {
        super(x, y, 40, 40);
        this.type = type;
        this.velX = velX;
        Random rand = new Random();

        // Mengatur properti berdasarkan tipe bola
        switch (type) {
            case PENALTY:
                this.score = -50;
                this.color = new Color(220, 20, 60); // Crimson Red
                this.displayText = "-50";
                break;
            case TIME_BONUS:
                this.score = 0; // Tidak mempengaruhi skor
                this.color = new Color(255, 215, 0); // Gold
                this.displayText = "+10s";
                break;
            case NORMAL:
            default:
                this.score = (rand.nextInt(10) + 1) * 10;
                this.color = new Color(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256));
                this.displayText = String.valueOf(this.score);
                break;
        }
    }

    public void update() {
        x += velX;
    }

    @Override
    public void draw(Graphics g) {
        g.setColor(color);
        g.fillOval(x, y, width, height);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        // Menengahkan teks di dalam bola
        int strWidth = g.getFontMetrics().stringWidth(displayText);
        g.drawString(displayText, x + (width - strWidth) / 2, y + height / 2 + 5);
    }

    public int getScore() {
        return score;
    }

    public BallType getType() {
        return type;
    }
}
