
/*
 * Saya Zaki Adam dengan NIM 2304934 mengerjakan Tugas Masa Depan Desain dan Pemrograman Berorientasi Objek C2 
 * untuk keberkahan-Nya maka dari itu tidak melakukan kecurangan seperti yang telah dispesifikasikan.
 * Aamiin.
 */
package model;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;

/**
 * Kelas PlayerCharacter merepresentasikan karakter yang dikendalikan oleh
 * pemain.
 * Kelas ini mengelola pergerakan, posisi, dan penggambaran karakter pemain.
 */
public class PlayerCharacter extends GameObject {
    // Kecepatan pergerakan horizontal dan vertikal.
    private int velX = 0;
    private int velY = 0;
    // Kecepatan konstan pemain.
    private final int speed = 5;
    // Gambar untuk karakter pemain.
    private BufferedImage playerImage;

    /**
     * Konstruktor untuk membuat PlayerCharacter baru.
     *
     * @param x Posisi awal x.
     * @param y Posisi awal y.
     */
    public PlayerCharacter(int x, int y) {
        super(x, y, 150, 150); // Memanggil konstruktor superclass dengan ukuran default.
        try {
            // Memuat gambar karakter dari file.
            playerImage = ImageIO.read(getClass().getResource("/assets/character/cat_player.png"));
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Gagal memuat gambar player!");
        }
    }

    /**
     * Memperbarui posisi pemain dan memastikan tidak keluar dari batas layar.
     *
     * @param gameWidth  Lebar area permainan.
     * @param gameHeight Tinggi area permainan.
     */
    public void update(int gameWidth, int gameHeight) {
        // Memperbarui posisi berdasarkan kecepatan.
        x += velX;
        y += velY;

        // Memastikan pemain tetap di dalam batas layar.
        if (x < 0)
            x = 0;
        if (x + width > gameWidth)
            x = gameWidth - width;
        if (y < 0)
            y = 0;
        if (y + height > gameHeight)
            y = gameHeight - height;
    }

    /**
     * Menggambar karakter pemain ke layar.
     * Jika gambar gagal dimuat, akan menggambar bentuk default.
     *
     * @param g Objek Graphics yang digunakan untuk menggambar.
     */
    @Override
    public void draw(Graphics g) {
        if (playerImage != null) {
            g.drawImage(playerImage, x, y, width, height, null);
        } else {
            // Gambar fallback jika gambar tidak ada.
            g.setColor(Color.YELLOW);
            g.fillOval(x, y, width, height);
            g.setColor(Color.BLACK);
            g.fillOval(x + 7, y + 8, 5, 5); // Mata kiri
            g.fillOval(x + 18, y + 8, 5, 5); // Mata kanan
            g.drawArc(x + 7, y + 12, 16, 10, 190, 160); // Senyum
        }
    }

    // --- METODE KONTROL GERAK ---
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
