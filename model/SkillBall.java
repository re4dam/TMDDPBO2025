
/*
 * Saya Zaki Adam dengan NIM 2304934 mengerjakan Tugas Masa Depan Desain dan Pemrograman Berorientasi Objek C2 
 * untuk keberkahan-Nya maka dari itu tidak melakukan kecurangan seperti yang telah dispesifikasikan.
 * Aamiin.
 */
package model;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.util.Random;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;

/**
 * Kelas SkillBall merepresentasikan bola-bola (objek) yang bisa ditangkap oleh
 * pemain.
 * Setiap bola memiliki tipe, skor, dan perilaku yang berbeda.
 */
public class SkillBall extends GameObject {

    /**
     * Enum untuk mendefinisikan tipe-tipe bola yang ada dalam game.
     */
    public enum BallType {
        NORMAL_IDLE, // Tikus diam
        NORMAL_RUN, // Tikus berlari
        PENALTY, // Bola penalti (bom)
        TIME_BONUS // Bola bonus waktu (susu)
    }

    private BallType type;
    private int score;
    private int velX; // Kecepatan horizontal
    private BufferedImage ballImage;
    private String displayText; // Teks yang ditampilkan pada bola (skor/bonus)

    /**
     * Konstruktor untuk membuat SkillBall baru.
     *
     * @param type   Tipe bola (dari enum BallType).
     * @param x      Posisi awal x.
     * @param y      Posisi awal y.
     * @param velX   Kecepatan horizontal.
     * @param width  Lebar bola.
     * @param height Tinggi bola.
     */
    public SkillBall(BallType type, int x, int y, int velX, int width, int height) {
        super(x, y, width, height);
        this.type = type;
        this.velX = velX;
        Random rand = new Random();
        String imagePath = "";

        // Menentukan properti bola berdasarkan tipenya.
        switch (type) {
            case PENALTY:
                this.width = 50;
                this.height = 50;
                this.score = -50;
                imagePath = "/assets/character/dynamite.png";
                this.displayText = "-50";
                break;
            case NORMAL_IDLE:
                this.width = 60;
                this.height = 60;
                this.score = rand.nextInt(26) + 25; // Skor 25-50
                imagePath = "/assets/character/mouse_idle-1.png";
                this.displayText = String.valueOf(this.score);
                break;
            case NORMAL_RUN:
                this.width = 60;
                this.height = 60;
                this.score = rand.nextInt(50) + 51; // Skor 51-100
                imagePath = "/assets/character/mouse_run-1.png";
                this.displayText = String.valueOf(this.score);
                break;
            case TIME_BONUS:
                this.width = 50;
                this.height = 50;
                this.score = 0;
                imagePath = "/assets/character/susu.png";
                this.displayText = "+10s";
                break;
        }

        try {
            if (!imagePath.isEmpty()) {
                ballImage = ImageIO.read(getClass().getResource(imagePath));
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Gagal memuat gambar: " + imagePath);
        }
    }

    /**
     * Memperbarui posisi bola berdasarkan kecepatannya.
     */
    public void update() {
        x += velX;
    }

    /**
     * Menggambar bola ke layar.
     * Bola akan dibalik secara horizontal jika bergerak ke kiri.
     *
     * @param g Objek Graphics untuk menggambar.
     */
    @Override
    public void draw(Graphics g) {
        if (ballImage != null) {
            if (this.velX > 0) {
                // Bergerak ke kanan, gambar normal.
                g.drawImage(ballImage, x, y, width, height, null);
            } else {
                // Bergerak ke kiri, gambar dibalik.
                g.drawImage(ballImage, x + width, y, x, y + height, 0, 0, ballImage.getWidth(), ballImage.getHeight(),
                        null);
            }
        } else {
            g.setColor(Color.GRAY);
            g.fillOval(x, y, width, height);
        }

        // Menggambar teks (skor/bonus) di tengah bola.
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        int strWidth = g.getFontMetrics().stringWidth(displayText);
        g.drawString(displayText, x + (width - strWidth) / 2, y + height / 2 + 5);
    }

    // --- GETTER ---
    public int getScore() {
        return score;
    }

    public BallType getType() {
        return type;
    }
}
