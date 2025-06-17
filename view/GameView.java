package view;

import viewmodel.GameViewModel;
import model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;

import javax.sound.sampled.*;
import java.net.URL;

public class GameView extends JFrame {
    private GameViewModel viewModel;
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);
    private JPanel menuPanel;
    private GamePanel gamePanel; // Panel game yang sesungguhnya
    private JTextField usernameField;
    private final int gameWidth = 800;
    private final int gameHeight = 600;

    private Clip backgroundMusicClip;

    public GameView() {
        this.viewModel = new GameViewModel(gameWidth, gameHeight);

        setTitle("Catch The Mouse!");
        setSize(gameWidth, gameHeight);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createMenuPanel();
        gamePanel = new GamePanel(viewModel);

        mainPanel.add(menuPanel, "Menu");
        mainPanel.add(gamePanel, "Game");

        add(mainPanel);

        viewModel.loadPlayers();

        playBackgroundMusic("/assets/audio/BattyMcFaddin.wav");
    }

    private void createMenuPanel() {
        // Gunakan ImagePanel yang sudah kita buat
        menuPanel = new ImagePanel("/assets/background/menu-2.png");
        menuPanel.setLayout(new BorderLayout(10, 10));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // --- Definisi Font dan Warna ---
        Font customFont = new Font("Verdana", Font.BOLD, 16); // Font untuk komponen (bisa ganti "Verdana" dengan
                                                              // "Arial")
        Font titleFont = new Font("Arial", Font.BOLD, 48); // Font khusus untuk judul
        Color fontColor = Color.WHITE; // Warna teks
        // Warna latar belakang semi-transparan (R, G, B, Alpha). Alpha 0-255.
        // Semakin tinggi alpha, semakin tidak transparan. 180 sekitar 70% opacity.
        Color semiTransparent = new Color(0, 0, 0, 180);

        // --- Panel Atas (Judul dan Input) ---
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        // 1. Tambahkan Judul
        JLabel titleLabel = new JLabel("Catch The Mouse!", SwingConstants.CENTER);
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(fontColor);
        topPanel.add(titleLabel, BorderLayout.NORTH);

        // Panel untuk input user (agar tetap di tengah)
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        inputPanel.setOpaque(false);

        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(customFont);
        usernameLabel.setForeground(fontColor);
        inputPanel.add(usernameLabel);

        usernameField = new JTextField(15);
        usernameField.setFont(customFont);
        inputPanel.add(usernameField);

        JButton playButton = new JButton("Play");
        playButton.setFont(customFont);
        inputPanel.add(playButton);

        topPanel.add(inputPanel, BorderLayout.CENTER);
        menuPanel.add(topPanel, BorderLayout.NORTH);

        // --- Tabel Skor (Tengah) ---
        JTable scoreTable = new JTable(viewModel.getTableModel());
        JScrollPane scrollPane = new JScrollPane(scoreTable);

        // 2. Atur Transparansi Parsial dan Font untuk Tabel
        scoreTable.setFont(customFont);
        scoreTable.setForeground(fontColor);
        scoreTable.setRowHeight(25); // Perbesar tinggi baris agar font tidak terpotong
        scoreTable.setOpaque(false);
        ((javax.swing.table.DefaultTableCellRenderer) scoreTable.getDefaultRenderer(Object.class)).setOpaque(false);

        scoreTable.getTableHeader().setFont(customFont); // Atur font untuk header tabel

        scrollPane.getViewport().setBackground(semiTransparent); // Latar belakang semi-transparan
        scrollPane.setOpaque(false);

        menuPanel.add(scrollPane, BorderLayout.CENTER);

        // --- Panel Bawah (Tombol Quit) ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setOpaque(false);

        JButton quitButton = new JButton("Quit");
        quitButton.setFont(customFont); // Atur font
        bottomPanel.add(quitButton);
        menuPanel.add(bottomPanel, BorderLayout.SOUTH);

        // --- Action Listeners (tidak berubah) ---
        playButton.addActionListener(e -> {
            String username = usernameField.getText();
            viewModel.processPlayer(username);
            if (username != null && !username.trim().isEmpty()) {
                viewModel.startGame();
                cardLayout.show(mainPanel, "Game");
                gamePanel.startGameLoop();
                gamePanel.requestFocusInWindow();
            }
        });

        quitButton.addActionListener(e -> {
            stopBackgroundMusic();
            viewModel.quitGame();
        });
    }

    private void playBackgroundMusic(String filePath) {
        try {
            URL audioUrl = getClass().getResource(filePath);
            if (audioUrl == null) {
                System.err.println("File musik tidak ditemukan di: " + filePath);
                return;
            }
            AudioInputStream audioInput = AudioSystem.getAudioInputStream(audioUrl);
            backgroundMusicClip = AudioSystem.getClip();
            backgroundMusicClip.open(audioInput);
            backgroundMusicClip.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            e.printStackTrace();
        }
    }

    private void stopBackgroundMusic() {
        if (backgroundMusicClip != null && backgroundMusicClip.isRunning()) {
            backgroundMusicClip.stop();
            backgroundMusicClip.close();
        }
    }

    class GamePanel extends JPanel implements ActionListener {
        private GameViewModel vm;
        private Timer timer;
        private boolean gameEndHandled = false; // Flag untuk mencegah handling berganda
        private BufferedImage backgroundImage;

        public GamePanel(GameViewModel vm) {
            this.vm = vm;
            setFocusable(true);

            // setBackground(Color.CYAN.darker()); // <-- 2. Hapus atau komentari baris ini

            // 3. Tambahkan blok try-catch untuk memuat gambar background
            try {
                backgroundImage = ImageIO.read(getClass().getResource("/assets/background/Design-Background.png"));
            } catch (IOException e) {
                e.printStackTrace();
                // Jika gagal, set warna latar sebagai cadangan
                setBackground(Color.GRAY);
            }

            addKeyListener(new KeyHandler());
            addMouseListener(new MouseHandler());

            timer = new Timer(16, this); // ~60 FPS
        }

        public void startGameLoop() {
            if (!timer.isRunning()) {
                gameEndHandled = false; // Reset flag saat memulai game baru
                timer.start();
            }
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (vm.isGameRunning()) {
                vm.updateGame();
                repaint();
            } else if (!gameEndHandled) {
                // Game sudah berhenti dan belum ditangani
                handleGameEnd();
            }
        }

        private void handleGameEnd() {
            gameEndHandled = true; // Set flag untuk mencegah pemanggilan berulang
            timer.stop();

            // Tampilkan kursor tunggu untuk feedback
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    vm.handleGameEnd();
                    return null;
                }

                @Override
                protected void done() {
                    // Kembalikan kursor dan lanjutkan alur
                    setCursor(Cursor.getDefaultCursor());

                    // Pesan dengan informasi waktu
                    String title = "Waktu Habis!";
                    String message = "Waktu bermain telah habis!\nSkor Akhir Anda: " + vm.getScore() +
                            "\nJumlah Bola Tertangkap: " + vm.getCount();

                    JOptionPane.showMessageDialog(GamePanel.this, message, title, JOptionPane.INFORMATION_MESSAGE);
                    cardLayout.show(mainPanel, "Menu");
                }
            }.execute();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            // 4. Gambar background terlebih dahulu agar berada di paling belakang
            if (backgroundImage != null) {
                // Gambar akan di-stretch untuk memenuhi seluruh area panel
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);
            }

            // Kode di bawah ini tidak berubah, akan menggambar objek di atas background
            vm.getPlayer().draw(g);
            vm.getLasso().draw(g);
            for (SkillBall ball : vm.getBalls()) {
                ball.draw(g);
            }

            drawUI(g);
        }

        private void drawUI(Graphics g) {
            // Gambar keranjang skor
            g.setColor(new Color(210, 180, 140));
            g.fillRect(gameWidth - 160, 10, 150, 100);
            g.setColor(Color.BLACK);
            g.drawRect(gameWidth - 160, 10, 150, 100);
            g.setFont(new Font("Arial", Font.BOLD, 16));
            g.drawString("Score: " + vm.getScore(), gameWidth - 150, 35);
            g.drawString("Count: " + vm.getCount(), gameWidth - 150, 55);

            // Tampilan timer
            int remainingTime = vm.getRemainingTime();
            if (vm.isTimeAlmostUp()) {
                g.setColor(Color.RED);
            } else {
                g.setColor(Color.BLACK);
            }
            g.drawString("Time: " + remainingTime + "s", gameWidth - 150, 85);
        }

        private class KeyHandler extends KeyAdapter {
            @Override
            public void keyPressed(KeyEvent e) {
                int key = e.getKeyCode();
                if (vm.isGameRunning()) {
                    if (key == KeyEvent.VK_UP)
                        vm.getPlayer().moveUp();
                    if (key == KeyEvent.VK_DOWN)
                        vm.getPlayer().moveDown();
                    if (key == KeyEvent.VK_LEFT)
                        vm.getPlayer().moveLeft();
                    if (key == KeyEvent.VK_RIGHT)
                        vm.getPlayer().moveRight();
                    if (key == KeyEvent.VK_SPACE) {
                        vm.stopGame(); // Ini akan mengubah gameRunning menjadi false
                    }
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                int key = e.getKeyCode();
                if (key == KeyEvent.VK_UP || key == KeyEvent.VK_DOWN)
                    vm.getPlayer().stopY();
                if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_RIGHT)
                    vm.getPlayer().stopX();
            }
        }

        private class MouseHandler extends MouseAdapter {
            @Override
            public void mousePressed(MouseEvent e) {
                if (vm.isGameRunning()) {
                    vm.getLasso().throwLasso(e.getX(), e.getY());
                }
            }
        }
    }

    class ImagePanel extends JPanel {
        private BufferedImage backgroundImage;

        public ImagePanel(String imagePath) {
            try {
                backgroundImage = ImageIO.read(getClass().getResource(imagePath));
            } catch (IOException e) {
                System.err.println("Tidak dapat memuat gambar background menu: " + imagePath);
                e.printStackTrace();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                // Gambar di-stretch untuk memenuhi panel
                g.drawImage(backgroundImage, 0, 0, this.getWidth(), this.getHeight(), this);
            }
        }
    }
}
