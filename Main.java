import javax.swing.SwingUtilities;
import view.GameView;
import viewmodel.GameViewModel;

public class Main {
    /*
     * Saya [Nama Anda] mengerjakan evaluasi Tugas Masa Depan dalam mata kuliah
     * Desain dan Pemrograman Berorientasi Objek untuk keberkahanNya maka saya
     * tidak melakukan kecurangan seperti yang telah dispesifikasikan. Aamiin.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Ganti baris ini
            GameView view = new GameView();
            view.setVisible(true);
        });
    }
}
