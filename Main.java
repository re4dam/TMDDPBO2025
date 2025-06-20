
/*
 * Saya Zaki Adam dengan NIM 2304934 mengerjakan Tugas Masa Depan Desain dan Pemrograman Berorientasi Objek C2 
 * untuk keberkahan-Nya maka dari itu tidak melakukan kecurangan seperti yang telah dispesifikasikan.
 * Aamiin.
 */
import javax.swing.SwingUtilities;
import view.GameView;

/**
 * Kelas utama untuk menjalankan aplikasi game.
 */
public class Main {
    /**
     * Metode utama yang akan dieksekusi saat program dijalankan.
     * Metode ini memastikan bahwa GUI dibuat dan ditampilkan di Event Dispatch
     * Thread (EDT)
     * untuk keamanan thread.
     *
     * @param args Argumen baris perintah (tidak digunakan).
     */
    public static void main(String[] args) {
        // Menjalankan pembuatan GUI di Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            // Membuat instance dari GameView
            GameView view = new GameView();
            // Menampilkan window game
            view.setVisible(true);
        });
    }
}
