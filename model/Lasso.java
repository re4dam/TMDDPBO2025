package model;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;

public class Lasso {
    private Point start;
    private Point end;
    private boolean isThrown = false;
    private boolean isRetracting = false;
    private SkillBall caughtBall = null;

    private final int maxLength = 300;
    private int currentLength = 0;
    private final int speed = 15;
    private double angle;

    public Lasso() {
        start = new Point(0, 0);
        end = new Point(0, 0);
    }

    public void setStart(int x, int y) {
        this.start.setLocation(x, y);
    }

    public void throwLasso(int targetX, int targetY) {
        if (!isThrown) {
            this.isThrown = true;
            this.isRetracting = false;
            this.caughtBall = null;
            this.currentLength = 0;
            this.angle = Math.atan2(targetY - start.y, targetX - start.x);
        }
    }

    public void update() {
        if (isThrown) {
            if (isRetracting) {
                // Proses menarik kembali laso
                if (currentLength > 0) {
                    currentLength -= speed;
                    if (caughtBall != null) {
                        // Bola yang tertangkap ikut tertarik
                        caughtBall.setX(start.x + (int) (currentLength * Math.cos(angle)));
                        caughtBall.setY(start.y + (int) (currentLength * Math.sin(angle)));
                    }
                }
                // Hapus pemanggilan reset() otomatis dari sini
            } else {
                // Proses melempar laso
                if (currentLength < maxLength) {
                    currentLength += speed;
                } else {
                    isRetracting = true; // Tarik kembali jika sudah maksimal
                }
            }
            end.setLocation(start.x + (int) (currentLength * Math.cos(angle)),
                    start.y + (int) (currentLength * Math.sin(angle)));
        }
    }

    public void draw(Graphics g) {
        if (isThrown) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setColor(new Color(139, 69, 19));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawLine(start.x, start.y, end.x, end.y);
        }
    }

    // Metode baru untuk memeriksa apakah laso sudah ditarik penuh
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

    public void reset() {
        isThrown = false;
        isRetracting = false;
        caughtBall = null;
        currentLength = 0;
    }
}
