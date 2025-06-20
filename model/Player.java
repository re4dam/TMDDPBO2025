
/*
 * Saya Zaki Adam dengan NIM 2304934 mengerjakan Tugas Masa Depan Desain dan Pemrograman Berorientasi Objek C2 
 * untuk keberkahan-Nya maka dari itu tidak melakukan kecurangan seperti yang telah dispesifikasikan.
 * Aamiin.
 */
package model;

/**
 * Kelas Player merepresentasikan data pemain, seperti username, skor, dan
 * jumlah bola yang dikumpulkan.
 * Kelas ini digunakan untuk menyimpan informasi pemain yang akan ditampilkan di
 * tabel skor.
 */
public class Player {
    private String username;
    private int skor;
    private int count;

    /**
     * Konstruktor untuk membuat objek Player baru.
     *
     * @param username Nama pemain.
     * @param skor     Skor awal pemain.
     * @param count    Jumlah bola awal yang dikumpulkan.
     */
    public Player(String username, int skor, int count) {
        this.username = username;
        this.skor = skor;
        this.count = count;
    }

    // --- GETTER ---
    public String getUsername() {
        return username;
    }

    public int getSkor() {
        return skor;
    }

    public int getCount() {
        return count;
    }

    // --- SETTER ---
    public void setSkor(int skor) {
        this.skor = skor;
    }

    public void setCount(int count) {
        this.count = count;
    }
}
