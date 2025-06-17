package model;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.util.Random;

import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;

public class SkillBall extends GameObject {

    // Enum untuk mendefinisikan tipe bola
    public enum BallType {
        NORMAL_IDLE,
        NORMAL_RUN,
        PENALTY,
        TIME_BONUS
    }

    private BallType type;
    private int score;
    private int velX;
    // private Color color;
    private BufferedImage ballImage;
    private String displayText;

    public SkillBall(BallType type, int x, int y, int velX, int width, int height) {
        super(x, y, width, height); // Sesuaikan ukuran
        this.type = type;
        this.velX = velX;
        Random rand = new Random();
        String imagePath = "";

        switch (type) {
            case PENALTY:
                this.width = 50;
                this.height = 50;
                this.score = -50;
                imagePath = "/assets/character/dynamite.png";
                this.displayText = "-50";
                break;
            case NORMAL_IDLE: // Tikus Santai
                this.width = 60;
                this.height = 60;
                this.score = rand.nextInt(26) + 25; // Skor 25-50
                imagePath = "/assets/character/mouse_idle-1.png";
                this.displayText = String.valueOf(this.score);
                break;
            case NORMAL_RUN: // Tikus Lari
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
                imagePath = "/assets/character/susu.png"; // Jika Anda punya aset susu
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

    public void update() {
        x += velX;
    }

    @Override
    public void draw(Graphics g) {
        if (ballImage != null) {
            // Cek arah pergerakan horizontal (velX)
            if (this.velX > 0) {
                // Jika bergerak ke kanan, gambar normal (aset asli menghadap kanan)
                g.drawImage(ballImage, x, y, width, height, null);
            } else {
                // Jika bergerak ke kiri, gambar dibalik secara horizontal
                // Caranya adalah dengan "membalik" koordinat tujuan x1 dan x2
                g.drawImage(ballImage,
                        x + width, // Koordinat x tujuan mulai dari kanan
                        y,
                        x, // Koordinat x tujuan berakhir di kiri
                        y + height,
                        0, 0, // Ambil seluruh area gambar sumber
                        ballImage.getWidth(),
                        ballImage.getHeight(),
                        null);
            }
        } else {
            // Fallback jika gambar gagal
            g.setColor(Color.GRAY);
            g.fillOval(x, y, width, height);
        }

        // Tetap gambar skornya agar jelas
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 14));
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
