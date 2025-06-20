
/*
 * Saya Zaki Adam dengan NIM 2304934 mengerjakan Tugas Masa Depan Desain dan Pemrograman Berorientasi Objek C2 
 * untuk keberkahan-Nya maka dari itu tidak melakukan kecurangan seperti yang telah dispesifikasikan.
 * Aamiin.
 */
package model;

import java.awt.Graphics;
import java.awt.Rectangle;

/**
 * Kelas abstrak GameObject berfungsi sebagai kerangka dasar untuk semua objek
 * yang ada di dalam game. Setiap objek game akan memiliki posisi (x, y) dan
 * dimensi (lebar, tinggi).
 */
public abstract class GameObject {
    // Koordinat posisi x dan y dari objek.
    protected int x, y;
    // Dimensi lebar dan tinggi dari objek.
    protected int width, height;

    /**
     * Konstruktor untuk membuat GameObject baru.
     *
     * @param x      Posisi awal pada sumbu x.
     * @param y      Posisi awal pada sumbu y.
     * @param width  Lebar objek.
     * @param height Tinggi objek.
     */
    public GameObject(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    // --- GETTER DAN SETTER ---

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

    /**
     * Metode abstrak untuk menggambar objek ke layar.
     * Implementasi spesifik akan ditentukan oleh subkelas.
     *
     * @param g Objek Graphics yang digunakan untuk menggambar.
     */
    public abstract void draw(Graphics g);

    /**
     * Mendapatkan batas-batas (bounding box) dari objek sebagai Rectangle.
     * Berguna untuk deteksi tabrakan.
     *
     * @return Rectangle yang merepresentasikan batas-batas objek.
     */
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }
}
