package viewmodel;

import model.*;
import javax.swing.table.DefaultTableModel;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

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
    private static final int GAME_DURATION = 30000; // 30 detik dalam milliseconds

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

    public void updateGame() {
        if (!gameRunning)
            return;

        // Cek apakah waktu sudah habis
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

    private void updateBalls() {
        Random rand = new Random();
        balls.removeIf(ball -> ball.getX() < -ball.getWidth() || ball.getX() > gameWidth);

        // Peluang untuk memunculkan objek baru
        if (rand.nextInt(100) < 4) { // Tingkat kemunculan, bisa disesuaikan
            int y = rand.nextInt(gameHeight - 50);
            int velX = rand.nextBoolean() ? rand.nextInt(3) + 1 : -(rand.nextInt(3) + 1);
            int x = velX > 0 ? -40 : gameWidth;

            SkillBall.BallType type;
            int chance = rand.nextInt(100);
            // Atur probabilitas kemunculan berdasarkan angka acak
            if (chance < 10) { // 10% kesempatan untuk tikus lari (0-9)
                type = SkillBall.BallType.NORMAL_RUN;
            } else if (chance < 30) { // 20% kesempatan untuk bola waktu (10-29)
                type = SkillBall.BallType.TIME_BONUS;
            } else if (chance < 60) { // 30% kesempatan untuk bola negatif (30-59)
                type = SkillBall.BallType.PENALTY;
            } else { // 40% kesempatan untuk bola biasa (60-99)
                type = SkillBall.BallType.NORMAL_IDLE;
            }

            balls.add(new SkillBall(type, x, y, velX, gameWidth, gameHeight));
        }

        for (SkillBall ball : balls) {
            ball.update();
        }
    }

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
                    score -= 50;
                    if (score < 0)
                        score = 0;
                    count--;
                    if (count < 0)
                        count = 0;
                    break;
                case TIME_BONUS:
                    gameStartTime += 10000;
                    break;
            }

            balls.remove(caughtBall);
            lasso.reset();
        }

        if (lasso.getCaughtBall() == null && lasso.isFullyRetracted()) {
            lasso.reset();
        }
    }

    private void resetGameState() {
        player.setX(gameWidth / 2);
        player.setY(gameHeight / 2);
        balls.clear();
        lasso.reset();
        this.score = 0;
        this.count = 0;
    }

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

    private void saveGame() {
        if (this.currentUsername == null || this.currentUsername.trim().isEmpty())
            return;
        try {
            if (this.score > 0 || this.count > 0) {
                String updateQuery = "UPDATE thasil SET skor = skor + " + this.score + ", count = count + " + this.count
                        + " WHERE username = '" + this.currentUsername + "'";
                db.createUpdate(updateQuery);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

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

    public void handleGameEnd() {
        saveGame();
        loadPlayers();
    }

    public void startGame() {
        resetGameState();
        gameStartTime = System.currentTimeMillis(); // Set waktu mulai game
        gameRunning = true;
    }

    public void stopGame() {
        if (gameRunning) {
            gameRunning = false;
        }
    }

    public void quitGame() {
        try {
            if (db != null)
                db.closeConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.exit(0);
    }

    // Method untuk mendapatkan sisa waktu
    public int getRemainingTime() {
        if (!gameRunning)
            return 0;
        long elapsed = System.currentTimeMillis() - gameStartTime;
        int remaining = (int) ((GAME_DURATION - elapsed) / 1000);
        return Math.max(0, remaining);
    }

    // Method untuk cek apakah waktu hampir habis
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
