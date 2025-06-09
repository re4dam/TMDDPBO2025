package model;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.util.Random;

/**
 * Merepresentasikan bola-bola skill yang bergerak dan memiliki skor.
 */
public class SkillBall extends GameObject {
    private int score;
    private int velX; // Hanya bergerak horizontal
    private Color color;

    public SkillBall(int x, int y, int velX, int width, int height) {
        super(x, y, 40, 40); // Ukuran bola
        this.velX = velX;
        Random rand = new Random();
        // Skor acak dalam kelipatan 10
        this.score = (rand.nextInt(10) + 1) * 10;
        // Warna acak
        this.color = new Color(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256));
    }

    // Memperbarui posisi bola
    public void update() {
        x += velX;
    }

    @Override
    public void draw(Graphics g) {
        g.setColor(color);
        g.fillOval(x, y, width, height);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        // Menengahkan teks skor di dalam bola
        String scoreStr = String.valueOf(score);
        int strWidth = g.getFontMetrics().stringWidth(scoreStr);
        g.drawString(scoreStr, x + (width - strWidth) / 2, y + height / 2 + 5);
    }

    public int getScore() {
        return score;
    }
}
