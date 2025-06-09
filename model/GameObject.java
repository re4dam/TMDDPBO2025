package model;

import java.awt.Graphics;
import java.awt.Rectangle;

/**
 * Kelas abstrak sebagai dasar untuk semua objek dalam game.
 * Menyimpan posisi dan dimensi.
 */
public abstract class GameObject {
    protected int x, y; // Posisi
    protected int width, height; // Dimensi

    public GameObject(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    // Getter dan Setter
    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    // Metode abstrak untuk menggambar objek
    public abstract void draw(Graphics g);

    // Mendapatkan kotak pembatas untuk deteksi tabrakan
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }
}
