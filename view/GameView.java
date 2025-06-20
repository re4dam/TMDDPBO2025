
/*
 * Saya Zaki Adam dengan NIM 2304934 mengerjakan Tugas Masa Depan Desain dan Pemrograman Berorientasi Objek C2 
 * untuk keberkahan-Nya maka dari itu tidak melakukan kecurangan seperti yang telah dispesifikasikan.
 * Aamiin.
 */
package view;

import viewmodel.GameViewModel;

// Import spesifik untuk Java AWT (Abstract Window Toolkit)
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

// Import spesifik untuk I/O dan URL
import java.io.IOException;
import java.net.URL;

// Import spesifik untuk Java Swing
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;

// Import spesifik untuk ImageIO
import javax.imageio.ImageIO;

// Import spesifik untuk Audio
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 * GameView adalah kelas utama untuk tampilan (view) dari aplikasi.
 * Ini mengelola jendela utama, panel menu, dan panel permainan.
 * Menggunakan CardLayout untuk beralih antara menu dan permainan.
 */
public class GameView extends JFrame {
    private GameViewModel viewModel;
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);
    private JPanel menuPanel;
    private GamePanel gamePanel;
    private JTextField usernameField;
    private final int gameWidth = 800;
    private final int gameHeight = 600;
    private Clip backgroundMusicClip;

    /**
     * Konstruktor untuk GameView.
     * Menginisialisasi frame utama, view model, dan semua komponen UI.
     */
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

    /**
     * Membuat dan mengatur panel menu utama.
     * Termasuk judul, input username, tabel skor, dan tombol-tombol.
     */
    private void createMenuPanel() {
        menuPanel = new ImagePanel("/assets/background/menu-2.png");
        menuPanel.setLayout(new BorderLayout(10, 10));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Font dan Warna
        Font customFont = new Font("Verdana", Font.BOLD, 16);
        Font titleFont = new Font("Arial", Font.BOLD, 48);
        Color fontColor = Color.WHITE;
        Color semiTransparent = new Color(0, 0, 0, 180);

        // Panel Atas (Judul dan Input)
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JLabel titleLabel = new JLabel("Catch The Mouse!", SwingConstants.CENTER);
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(fontColor);
        topPanel.add(titleLabel, BorderLayout.NORTH);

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

        // Tabel Skor (Tengah)
        JTable scoreTable = new JTable(viewModel.getTableModel());
        JScrollPane scrollPane = new JScrollPane(scoreTable);
        scoreTable.setFont(customFont);
        scoreTable.setForeground(fontColor);
        scoreTable.setRowHeight(25);
        scoreTable.setOpaque(false);
        ((javax.swing.table.DefaultTableCellRenderer) scoreTable.getDefaultRenderer(Object.class)).setOpaque(false);
        scoreTable.getTableHeader().setFont(customFont);
        scrollPane.getViewport().setBackground(semiTransparent);
        scrollPane.setOpaque(false);
        menuPanel.add(scrollPane, BorderLayout.CENTER);

        // Panel Bawah (Tombol Quit)
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setOpaque(false);
        JButton quitButton = new JButton("Quit");
        quitButton.setFont(customFont);
        bottomPanel.add(quitButton);
        menuPanel.add(bottomPanel, BorderLayout.SOUTH);

        // Action Listeners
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

    /**
     * Memutar musik latar belakang.
     * 
     * @param filePath Path ke file audio.
     */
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

    /**
     * Menghentikan musik latar belakang.
     */
    private void stopBackgroundMusic() {
        if (backgroundMusicClip != null && backgroundMusicClip.isRunning()) {
            backgroundMusicClip.stop();
            backgroundMusicClip.close();
        }
    }

    /**
     * Inner class untuk panel permainan utama.
     * Mengelola loop permainan, menggambar semua objek, dan menangani input.
     */
    class GamePanel extends JPanel implements ActionListener {
        private GameViewModel vm;
        private Timer timer;
        private boolean gameEndHandled = false;
        private BufferedImage backgroundImage;

        public GamePanel(GameViewModel vm) {
            this.vm = vm;
            setFocusable(true);
            try {
                backgroundImage = ImageIO.read(getClass().getResource("/assets/background/Design-Background.png"));
            } catch (IOException e) {
                e.printStackTrace();
                setBackground(Color.GRAY);
            }
            addKeyListener(new KeyHandler());
            addMouseListener(new MouseHandler());
            timer = new Timer(16, this); // ~60 FPS
        }

        public void startGameLoop() {
            if (!timer.isRunning()) {
                gameEndHandled = false;
                timer.start();
            }
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (vm.isGameRunning()) {
                vm.updateGame();
                repaint();
            } else if (!gameEndHandled) {
                handleGameEnd();
            }
        }

        private void handleGameEnd() {
            gameEndHandled = true;
            timer.stop();
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    vm.handleGameEnd();
                    return null;
                }

                @Override
                protected void done() {
                    setCursor(Cursor.getDefaultCursor());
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
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);
            }
            vm.getPlayer().draw(g);
            vm.getLasso().draw(g);
            for (model.SkillBall ball : vm.getBalls()) {
                ball.draw(g);
            }
            drawUI(g);
        }

        private void drawUI(Graphics g) {
            g.setColor(new Color(210, 180, 140));
            g.fillRect(gameWidth - 160, 10, 150, 100);
            g.setColor(Color.BLACK);
            g.drawRect(gameWidth - 160, 10, 150, 100);
            g.setFont(new Font("Arial", Font.BOLD, 16));
            g.drawString("Score: " + vm.getScore(), gameWidth - 150, 35);
            g.drawString("Count: " + vm.getCount(), gameWidth - 150, 55);
            int remainingTime = vm.getRemainingTime();
            g.setColor(vm.isTimeAlmostUp() ? Color.RED : Color.BLACK);
            g.drawString("Time: " + remainingTime + "s", gameWidth - 150, 85);
        }

        private class KeyHandler extends KeyAdapter {
            @Override
            public void keyPressed(KeyEvent e) {
                if (vm.isGameRunning()) {
                    int key = e.getKeyCode();
                    if (key == KeyEvent.VK_UP)
                        vm.getPlayer().moveUp();
                    if (key == KeyEvent.VK_DOWN)
                        vm.getPlayer().moveDown();
                    if (key == KeyEvent.VK_LEFT)
                        vm.getPlayer().moveLeft();
                    if (key == KeyEvent.VK_RIGHT)
                        vm.getPlayer().moveRight();
                    if (key == KeyEvent.VK_SPACE)
                        vm.stopGame();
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

    /**
     * Inner class untuk panel yang dapat menampilkan gambar sebagai latar belakang.
     */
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
                g.drawImage(backgroundImage, 0, 0, this.getWidth(), this.getHeight(), this);
            }
        }
    }
}
