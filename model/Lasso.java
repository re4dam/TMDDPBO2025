
/*
 * Saya Zaki Adam dengan NIM 2304934 mengerjakan Tugas Masa Depan Desain dan Pemrograman Berorientasi Objek C2 
 * untuk keberkahan-Nya maka dari itu tidak melakukan kecurangan seperti yang telah dispesifikasikan.
 * Aamiin.
 */
package model;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;

/**
 * Kelas Lasso merepresentasikan laso yang digunakan pemain untuk menangkap
 * bola.
 * Mengelola keadaan seperti terlempar, menarik kembali, dan bola yang
 * ditangkap.
 */
public class Lasso {
    // Titik awal dan akhir dari laso.
    private Point start;
    private Point end;
    // Status apakah laso sedang dilempar atau ditarik.
    private boolean isThrown = false;
    private boolean isRetracting = false;
    // Bola yang berhasil ditangkap oleh laso.
    private SkillBall caughtBall = null;

    // Properti laso.
    private final int maxLength = 300; // Panjang maksimal laso.
    private int currentLength = 0; // Panjang saat ini.
    private final int speed = 15; // Kecepatan lempar/tarik.
    private double angle; // Sudut lemparan.

    /**
     * Konstruktor untuk membuat objek Lasso baru.
     */
    public Lasso() {
        start = new Point(0, 0);
        end = new Point(0, 0);
    }

    /**
     * Mengatur posisi awal laso.
     * 
     * @param x Koordinat x.
     * @param y Koordinat y.
     */
    public void setStart(int x, int y) {
        this.start.setLocation(x, y);
    }

    /**
     * Memulai aksi melempar laso ke arah target.
     * 
     * @param targetX Koordinat x target.
     * @param targetY Koordinat y target.
     */
    public void throwLasso(int targetX, int targetY) {
        if (!isThrown) {
            this.isThrown = true;
            this.isRetracting = false;
            this.caughtBall = null;
            this.currentLength = 0;
            this.angle = Math.atan2(targetY - start.y, targetX - start.x);
        }
    }

    /**
     * Memperbarui posisi dan status laso di setiap frame.
     */
    public void update() {
        if (isThrown) {
            if (isRetracting) {
                // Proses menarik kembali laso.
                if (currentLength > 0) {
                    currentLength -= speed;
                    if (caughtBall != null) {
                        // Bola yang tertangkap ikut tertarik.
                        caughtBall.setX(start.x + (int) (currentLength * Math.cos(angle)));
                        caughtBall.setY(start.y + (int) (currentLength * Math.sin(angle)));
                    }
                }
            } else {
                // Proses melempar laso.
                if (currentLength < maxLength) {
                    currentLength += speed;
                } else {
                    isRetracting = true; // Tarik kembali jika sudah maksimal.
                }
            }
            // Perbarui posisi ujung laso.
            end.setLocation(start.x + (int) (currentLength * Math.cos(angle)),
                    start.y + (int) (currentLength * Math.sin(angle)));
        }
    }

    /**
     * Menggambar laso ke layar.
     * 
     * @param g Objek Graphics untuk menggambar.
     */
    public void draw(Graphics g) {
        if (isThrown) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setColor(new Color(139, 69, 19)); // Warna coklat.
            g2d.setStroke(new BasicStroke(2));
            g2d.drawLine(start.x, start.y, end.x, end.y);
        }
    }

    // --- GETTER DAN SETTER STATUS ---

    public boolean isFullyRetracted() {
        return isRetracting && currentLength <= 0;
    }

    public boolean isRetracting() {
        return isRetracting;
    }

    public void startRetracting() {
        this.isRetracting = true;
    }

    public void setCaughtBall(SkillBall ball) {
        this.caughtBall = ball;
    }

    public SkillBall getCaughtBall() {
        return this.caughtBall;
    }

    public Point getEnd() {
        return end;
    }

    public boolean isThrown() {
        return isThrown;
    }

    /**
     * Mereset status laso ke keadaan awal.
     */
    public void reset() {
        isThrown = false;
        isRetracting = false;
        caughtBall = null;
        currentLength = 0;
    }
}
