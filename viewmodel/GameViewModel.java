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

    private PlayerCharacter player;
    private List<SkillBall> balls;
    private Lasso lasso;

    private String currentUsername;
    private int score = 0;
    private int count = 0;
    private boolean gameRunning = false;
    private final int gameWidth;
    private final int gameHeight;

    public GameViewModel(int gameWidth, int gameHeight) {
        this.gameWidth = gameWidth;
        this.gameHeight = gameHeight;
        try {
            this.db = new DB();
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.tableModel = new DefaultTableModel(new String[] { "Username", "Score", "Count" }, 0);
        this.balls = new ArrayList<>();
        this.lasso = new Lasso();
        this.player = new PlayerCharacter(gameWidth / 2, gameHeight / 2);
    }

    public void updateGame() {
        if (!gameRunning)
            return;

        player.update();
        lasso.setStart(player.getX() + player.getWidth() / 2, player.getY() + player.getHeight() / 2);
        lasso.update();

        updateBalls();
        checkCollisions(); // Panggil logika tabrakan yang sudah diperbaiki
    }

    private void updateBalls() {
        Random rand = new Random();
        balls.removeIf(ball -> ball.getX() < -ball.getWidth() || ball.getX() > gameWidth);

        if (rand.nextInt(100) < 2) {
            int y = rand.nextInt(gameHeight / 2 - 50);
            balls.add(new SkillBall(-40, y, rand.nextInt(3) + 1, gameWidth, gameHeight));
        }
        if (rand.nextInt(100) < 2) {
            int y = rand.nextInt(gameHeight / 2 - 50) + gameHeight / 2;
            balls.add(new SkillBall(gameWidth, y, -(rand.nextInt(3) + 1), gameWidth, gameHeight));
        }

        for (SkillBall ball : balls) {
            ball.update();
        }
    }

    private void checkCollisions() {
        // Cek tabrakan laso dengan bola (saat laso dilempar, bukan ditarik)
        if (lasso.isThrown() && !lasso.isRetracting() && lasso.getCaughtBall() == null) {
            for (SkillBall ball : balls) {
                if (ball.getBounds().contains(lasso.getEnd())) {
                    lasso.setCaughtBall(ball);
                    lasso.startRetracting();
                    break;
                }
            }
        }

        // Cek jika bola berhasil ditarik penuh ke pemain
        if (lasso.getCaughtBall() != null && lasso.isFullyRetracted()) {
            SkillBall caughtBall = lasso.getCaughtBall();
            score += caughtBall.getScore();
            count++;
            balls.remove(caughtBall);
            lasso.reset(); // ViewModel yang memerintahkan laso untuk reset
        }

        // BUG FIX: Reset laso jika gagal menangkap bola dan sudah ditarik penuh
        if (lasso.getCaughtBall() == null && lasso.isFullyRetracted()) {
            lasso.reset();
        }
    }

    private void resetGameState() {
        // BUG FIX: Reset state game setiap kali permainan baru dimulai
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

    public void saveGame() {
        if (this.currentUsername == null || this.currentUsername.trim().isEmpty())
            return;
        try {
            // Hanya update jika ada skor atau count yang didapat
            if (this.score > 0 || this.count > 0) {
                String updateQuery = "UPDATE thasil SET skor = skor + " + this.score + ", count = count + " + this.count
                        + " WHERE username = '" + this.currentUsername + "'";
                db.createUpdate(updateQuery);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.score = 0;
        this.count = 0;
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

    public void startGame() {
        resetGameState(); // Panggil metode reset di sini
        gameRunning = true;
    }

    public void stopGame() {
        gameRunning = false;
        saveGame();
        loadPlayers();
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
}
