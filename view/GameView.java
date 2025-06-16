package view;

import viewmodel.GameViewModel;
import model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GameView extends JFrame {
    private GameViewModel viewModel;
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);
    private JPanel menuPanel;
    private GamePanel gamePanel; // Panel game yang sesungguhnya
    private JTextField usernameField;
    private final int gameWidth = 800;
    private final int gameHeight = 600;

    public GameView() {
        // ViewModel diinisialisasi di sini dan dikirim ke GamePanel
        this.viewModel = new GameViewModel(gameWidth, gameHeight);

        setTitle("Collect the Skill Balls");
        setSize(gameWidth, gameHeight);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createMenuPanel();
        gamePanel = new GamePanel(viewModel); // Inisialisasi GamePanel

        mainPanel.add(menuPanel, "Menu");
        mainPanel.add(gamePanel, "Game");

        add(mainPanel);

        viewModel.loadPlayers();
    }

    private void createMenuPanel() {
        menuPanel = new JPanel(new BorderLayout(10, 10));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        topPanel.add(new JLabel("Username:"));
        usernameField = new JTextField(15);
        topPanel.add(usernameField);

        JButton playButton = new JButton("Play");
        topPanel.add(playButton);
        menuPanel.add(topPanel, BorderLayout.NORTH);

        JTable scoreTable = new JTable(viewModel.getTableModel());
        JScrollPane scrollPane = new JScrollPane(scoreTable);
        menuPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton quitButton = new JButton("Quit");
        bottomPanel.add(quitButton);
        menuPanel.add(bottomPanel, BorderLayout.SOUTH);

        playButton.addActionListener(e -> {
            String username = usernameField.getText();
            viewModel.processPlayer(username);
            if (username != null && !username.trim().isEmpty()) {
                viewModel.startGame();
                cardLayout.show(mainPanel, "Game");
                gamePanel.startGameLoop(); // Memulai game loop panel
                gamePanel.requestFocusInWindow();
            }
        });

        quitButton.addActionListener(e -> viewModel.quitGame());
    }

    // Panel internal untuk logika dan penggambaran game
    class GamePanel extends JPanel implements ActionListener {
        private GameViewModel vm;
        private Timer timer;

        public GamePanel(GameViewModel vm) {
            this.vm = vm;
            setFocusable(true);
            setBackground(Color.CYAN.darker());

            addKeyListener(new KeyHandler());
            addMouseListener(new MouseHandler());

            timer = new Timer(16, this); // ~60 FPS
        }

        public void startGameLoop() {
            if (!timer.isRunning()) {
                timer.start();
            }
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            boolean wasRunning = vm.isGameRunning();
            vm.updateGame();
            repaint();

            // Menjalankan operasi database di background thread
            if (wasRunning && !vm.isGameRunning()) {
                timer.stop(); // Hentikan game loop segera

                // Gunakan SwingWorker untuk menjalankan tugas berat di background
                new SwingWorker<Void, Void>() {
                    @Override
                    protected Void doInBackground() throws Exception {
                        // Operasi ini berjalan di background, tidak akan membuat UI macet
                        vm.handleGameEnd();
                        return null;
                    }

                    @Override
                    protected void done() {
                        // **PERBAIKAN: Tampilkan popup untuk semua kondisi akhir permainan**
                        String title;
                        String message;

                        // Tentukan pesan berdasarkan cara permainan berakhir
                        if (vm.getTimeLeft() <= 0) {
                            title = "Waktu Habis";
                            message = "Waktu Habis! Skor Akhir Anda: " + vm.getScore();
                        } else {
                            title = "Permainan Dihentikan";
                            message = "Permainan dihentikan. Skor Akhir Anda: " + vm.getScore();
                        }

                        JOptionPane.showMessageDialog(GamePanel.this, message, title, JOptionPane.INFORMATION_MESSAGE);

                        // Pindah kembali ke menu utama setelah pengguna menutup popup
                        cardLayout.show(mainPanel, "Menu");
                    }
                }.execute();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            // Gambar semua objek game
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
            g.fillRect(gameWidth - 160, 10, 150, 70);
            g.setColor(Color.BLACK);
            g.drawRect(gameWidth - 160, 10, 150, 70);
            g.setFont(new Font("Arial", Font.BOLD, 16));
            g.drawString("Score: " + vm.getScore(), gameWidth - 150, 35);
            g.drawString("Count: " + vm.getCount(), gameWidth - 150, 65);

            // Gambar timer
            g.setFont(new Font("Arial", Font.BOLD, 24));
            g.setColor(Color.WHITE);
            g.drawString("Waktu: " + vm.getTimeLeft(), 20, 35);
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
                        vm.stopGame(); // Hanya mengubah state, tidak memblokir UI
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
}
