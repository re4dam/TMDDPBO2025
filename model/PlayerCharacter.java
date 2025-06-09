package model;

import java.awt.Color;
import java.awt.Graphics;

/**
 * Merepresentasikan karakter pemain yang dapat digerakkan.
 */
public class PlayerCharacter extends GameObject {
    private int velX = 0; // Kecepatan horizontal
    private int velY = 0; // Kecepatan vertikal
    private final int speed = 5; // Kecepatan gerak

    public PlayerCharacter(int x, int y) {
        super(x, y, 30, 30); // Ukuran pemain
    }

    // Memperbarui posisi pemain berdasarkan kecepatan
    public void update() {
        x += velX;
        y += velY;
    }

    @Override
    public void draw(Graphics g) {
        // Menggambar wajah tersenyum sederhana untuk pemain
        g.setColor(Color.YELLOW);
        g.fillOval(x, y, width, height);
        g.setColor(Color.BLACK);
        g.fillOval(x + 7, y + 8, 5, 5); // Mata kiri
        g.fillOval(x + 18, y + 8, 5, 5); // Mata kanan
        g.drawArc(x + 7, y + 12, 16, 10, 190, 160); // Senyum
    }

    // Metode untuk mengontrol pergerakan
    public void moveUp() {
        velY = -speed;
    }

    public void moveDown() {
        velY = speed;
    }

    public void moveLeft() {
        velX = -speed;
    }

    public void moveRight() {
        velX = speed;
    }

    public void stopY() {
        velY = 0;
    }

    public void stopX() {
        velX = 0;
    }
}
