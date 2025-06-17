package model;

import java.awt.Color;
import java.awt.Graphics;
// import Image
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;
import java.io.IOException;

/**
 * Merepresentasikan karakter pemain yang dapat digerakkan.
 */
public class PlayerCharacter extends GameObject {
    private int velX = 0; // Kecepatan horizontal
    private int velY = 0; // Kecepatan vertikal
    private final int speed = 5; // Kecepatan gerak
    private BufferedImage playerImage;

    public PlayerCharacter(int x, int y) {
        super(x, y, 150, 150); // Ukuran pemain
        try {
            // Load gambar kucing dari folder
            playerImage = ImageIO.read(getClass().getResource("/assets/character/cat_player.png"));
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Gagal memuat gambar player!");
        }
    }

    // Memperbarui posisi pemain berdasarkan kecepatan
    public void update(int gameWidth, int gameHeight) {
        // Perbarui posisi seperti biasa
        x += velX;
        y += velY;

        // Tambahkan pemeriksaan batas di bawah ini

        // Batas kiri layar
        if (x < 0) {
            x = 0;
        }
        // Batas kanan layar
        if (x + width > gameWidth) {
            x = gameWidth - width;
        }
        // Batas atas layar
        if (y < 0) {
            y = 0;
        }
        // Batas bawah layar
        if (y + height > gameHeight) {
            y = gameHeight - height;
        }
    }

    @Override
    public void draw(Graphics g) {
        if (playerImage != null) {
            g.drawImage(playerImage, x, y, width, height, null);
        } else {
            // Menggambar wajah tersenyum sederhana untuk pemain
            g.setColor(Color.YELLOW);
            g.fillOval(x, y, width, height);
            g.setColor(Color.BLACK);
            g.fillOval(x + 7, y + 8, 5, 5); // Mata kiri
            g.fillOval(x + 18, y + 8, 5, 5); // Mata kanan
            g.drawArc(x + 7, y + 12, 16, 10, 190, 160); // Senyum
        }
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
