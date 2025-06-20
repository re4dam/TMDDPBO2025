
/*
 * Saya Zaki Adam dengan NIM 2304934 mengerjakan Tugas Masa Depan Desain dan Pemrograman Berorientasi Objek C2 
 * untuk keberkahan-Nya maka dari itu tidak melakukan kecurangan seperti yang telah dispesifikasikan.
 * Aamiin.
 */
package viewmodel;

// Import spesifik dari paket model
import model.DB;
import model.Lasso;
import model.PlayerCharacter;
import model.SkillBall;

// Import spesifik dari paket lainnya
import javax.swing.table.DefaultTableModel;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * GameViewModel bertindak sebagai perantara antara View (GameView) dan Model.
 * Ini berisi semua logika permainan, status, dan data yang diperlukan.
 */
public class GameViewModel {
    private DB db;
    private DefaultTableModel tableModel;

    // Objek-objek game
    private PlayerCharacter player;
    private List<SkillBall> balls;
    private Lasso lasso;

    // Status Game
    private String currentUsername;
    private int score = 0;
    private int count = 0;
    private boolean gameRunning = false;
    private final int gameWidth;
    private final int gameHeight;

    // Timer game
    private long gameStartTime;
    private static final int GAME_DURATION = 30000; // 30 detik

    /**
     * Konstruktor untuk GameViewModel.
     * 
     * @param gameWidth  Lebar area permainan.
     * @param gameHeight Tinggi area permainan.
     */
    public GameViewModel(int gameWidth, int gameHeight) {
        this.gameWidth = gameWidth;
        this.gameHeight = gameHeight;
        try {
            this.db = new DB();
        } catch (Exception e) {
            e.printStackTrace();
        }

        this.tableModel = new DefaultTableModel(new String[] { "Username", "Score", "Count" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        this.balls = new ArrayList<>();
        this.lasso = new Lasso();
        this.player = new PlayerCharacter(gameWidth / 2, gameHeight / 2);
    }

    /**
     * Memperbarui semua logika permainan untuk setiap frame.
     * Termasuk pergerakan pemain, laso, bola, dan deteksi tabrakan.
     */
    public void updateGame() {
        if (!gameRunning)
            return;

        if (System.currentTimeMillis() - gameStartTime >= GAME_DURATION) {
            gameRunning = false;
            return;
        }

        player.update(gameWidth, gameHeight);
        lasso.setStart(player.getX() + player.getWidth() / 2, player.getY() + player.getHeight() / 2);
        lasso.update();
        updateBalls();
        checkCollisions();
    }

    /**
     * Mengelola kemunculan dan pergerakan bola-bola di layar.
     */
    private void updateBalls() {
        Random rand = new Random();
        balls.removeIf(ball -> ball.getX() < -ball.getWidth() || ball.getX() > gameWidth);

        if (rand.nextInt(100) < 4) {
            int y = rand.nextInt(gameHeight - 50);
            int velX = rand.nextBoolean() ? rand.nextInt(3) + 1 : -(rand.nextInt(3) + 1);
            int x = velX > 0 ? -40 : gameWidth;

            SkillBall.BallType type;
            int chance = rand.nextInt(100);
            if (chance < 10)
                type = SkillBall.BallType.NORMAL_RUN;
            else if (chance < 30)
                type = SkillBall.BallType.TIME_BONUS;
            else if (chance < 60)
                type = SkillBall.BallType.PENALTY;
            else
                type = SkillBall.BallType.NORMAL_IDLE;
            balls.add(new SkillBall(type, x, y, velX, 0, 0)); // Ukuran diatur di konstruktor SkillBall
        }

        for (SkillBall ball : balls) {
            ball.update();
        }
    }

    /**
     * Memeriksa dan menangani tabrakan antara laso dan bola.
     */
    private void checkCollisions() {
        if (lasso.isThrown() && !lasso.isRetracting() && lasso.getCaughtBall() == null) {
            for (SkillBall ball : balls) {
                if (ball.getBounds().contains(lasso.getEnd())) {
                    lasso.setCaughtBall(ball);
                    lasso.startRetracting();
                    break;
                }
            }
        }

        if (lasso.getCaughtBall() != null && lasso.isFullyRetracted()) {
            SkillBall caughtBall = lasso.getCaughtBall();
            switch (caughtBall.getType()) {
                case NORMAL_IDLE:
                case NORMAL_RUN:
                    score += caughtBall.getScore();
                    count++;
                    break;
                case PENALTY:
                    score = Math.max(0, score - 50);
                    count = Math.max(0, count - 1);
                    break;
                case TIME_BONUS:
                    gameStartTime += 10000; // Tambah 10 detik
                    break;
            }
            balls.remove(caughtBall);
            lasso.reset();
        }

        if (lasso.getCaughtBall() == null && lasso.isFullyRetracted()) {
            lasso.reset();
        }
    }

    /**
     * Mereset status permainan ke keadaan awal.
     */
    private void resetGameState() {
        player.setX(gameWidth / 2);
        player.setY(gameHeight / 2);
        balls.clear();
        lasso.reset();
        this.score = 0;
        this.count = 0;
    }

    /**
     * Memproses username pemain: memeriksa apakah sudah ada di DB atau membuat
     * entri baru.
     * 
     * @param username Nama pemain.
     */
    public void processPlayer(String username) {
        if (username == null || username.trim().isEmpty()) {
            gameRunning = false;
            return;
        }
        this.currentUsername = username;
        try {
            String checkUserQuery = "SELECT * FROM thasil WHERE username = '" + username + "'";
            db.createQuery(checkUserQuery);
            ResultSet rs = db.getResult();
            if (!rs.next()) {
                String insertQuery = "INSERT INTO thasil (username, skor, count) VALUES ('" + username + "', 0, 0)";
                db.createUpdate(insertQuery);
            }
            db.closeResult();
            loadPlayers();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Menyimpan skor dan jumlah bola pemain saat ini ke database.
     */
    private void saveGame() {
        if (this.currentUsername == null || this.currentUsername.trim().isEmpty())
            return;
        try {
            if (this.score > 0 || this.count > 0) {
                String updateQuery = "UPDATE thasil SET skor = skor + " + this.score + ", count = count + " + this.count
                        +
                        " WHERE username = '" + this.currentUsername + "'";
                db.createUpdate(updateQuery);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Memuat data semua pemain dari database dan menampilkannya di tabel.
     */
    public void loadPlayers() {
        tableModel.setRowCount(0);
        try {
            db.createQuery("SELECT * FROM thasil ORDER BY skor DESC");
            ResultSet rs = db.getResult();
            while (rs.next()) {
                tableModel.addRow(new Object[] { rs.getString("username"), rs.getInt("skor"), rs.getInt("count") });
            }
            db.closeResult();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Menangani logika akhir permainan, seperti menyimpan skor.
     */
    public void handleGameEnd() {
        saveGame();
        loadPlayers();
    }

    /**
     * Memulai permainan.
     */
    public void startGame() {
        resetGameState();
        gameStartTime = System.currentTimeMillis();
        gameRunning = true;
    }

    /**
     * Menghentikan permainan.
     */
    public void stopGame() {
        if (gameRunning) {
            gameRunning = false;
        }
    }

    /**
     * Keluar dari aplikasi dan menutup koneksi database.
     */
    public void quitGame() {
        try {
            if (db != null)
                db.closeConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.exit(0);
    }

    // --- GETTER ---
    public int getRemainingTime() {
        if (!gameRunning)
            return 0;
        long elapsed = System.currentTimeMillis() - gameStartTime;
        return Math.max(0, (int) ((GAME_DURATION - elapsed) / 1000));
    }

    public boolean isTimeAlmostUp() {
        return getRemainingTime() <= 5;
    }

    public PlayerCharacter getPlayer() {
        return player;
    }

    public List<SkillBall> getBalls() {
        return balls;
    }

    public Lasso getLasso() {
        return lasso;
    }

    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    public int getScore() {
        return score;
    }

    public int getCount() {
        return count;
    }

    public boolean isGameRunning() {
        return gameRunning;
    }
}
