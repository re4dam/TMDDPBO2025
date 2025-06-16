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

    // Fitur Time Trial
    private static final int TIME_LIMIT = 60; // Batas waktu 60 detik
    private long startTime;
    private int timeLeft;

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

        updateTimer();
        player.update();
        lasso.setStart(player.getX() + player.getWidth() / 2, player.getY() + player.getHeight() / 2);
        lasso.update();
        updateBalls();
        checkCollisions();
    }

    private void updateTimer() {
        long elapsed = (System.currentTimeMillis() - startTime) / 1000;
        timeLeft = TIME_LIMIT - (int) elapsed;

        if (timeLeft <= 0) {
            timeLeft = 0;
            stopGame();
        }
    }

    private void updateBalls() {
        Random rand = new Random();
        balls.removeIf(ball -> ball.getX() < -ball.getWidth() || ball.getX() > gameWidth);

        // Peluang 4% per frame untuk memunculkan bola baru
        if (rand.nextInt(100) < 4) {
            int y = rand.nextInt(gameHeight - 50); // Posisi Y acak
            int velX = rand.nextBoolean() ? rand.nextInt(3) + 1 : -(rand.nextInt(3) + 1); // Arah acak
            int x = velX > 0 ? -40 : gameWidth;

            // Tentukan tipe bola yang akan muncul secara acak
            SkillBall.BallType type;
            int typeChance = rand.nextInt(100);
            if (typeChance < 15) { // 15% kesempatan untuk bola penalti
                type = SkillBall.BallType.PENALTY;
            } else if (typeChance < 30) { // 15% kesempatan untuk bola bonus waktu
                type = SkillBall.BallType.TIME_BONUS;
            } else { // 70% kesempatan untuk bola normal
                type = SkillBall.BallType.NORMAL;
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

            // Logika baru berdasarkan tipe bola
            switch (caughtBall.getType()) {
                case NORMAL:
                    score += caughtBall.getScore();
                    count++;
                    break;
                case PENALTY:
                    score -= 50;
                    if (score < 0)
                        score = 0; // Skor tidak boleh negatif
                    count--;
                    if (count < 0)
                        count = 0; // Count tidak boleh negatif
                    break;
                case TIME_BONUS:
                    addTime(10); // Tambah 10 detik
                    // Count tidak bertambah untuk bola bonus
                    break;
            }

            balls.remove(caughtBall);
            lasso.reset();
        }

        if (lasso.getCaughtBall() == null && lasso.isFullyRetracted()) {
            lasso.reset();
        }
    }

    // Metode untuk menambah waktu
    private void addTime(int seconds) {
        this.startTime += seconds * 1000;
    }

    private void resetGameState() {
        player.setX(gameWidth / 2);
        player.setY(gameHeight / 2);
        balls.clear();
        lasso.reset();
        this.score = 0;
        this.count = 0;
        this.startTime = System.currentTimeMillis();
        this.timeLeft = TIME_LIMIT;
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
            if (this.score > 0 || this.count > 0) { // Hanya update jika ada perubahan positif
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

    public int getTimeLeft() {
        return timeLeft;
    }
}
