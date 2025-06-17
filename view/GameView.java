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
        this.viewModel = new GameViewModel(gameWidth, gameHeight);

        setTitle("Collect the Skill Balls");
        setSize(gameWidth, gameHeight);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createMenuPanel();
        gamePanel = new GamePanel(viewModel);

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
                gamePanel.startGameLoop();
                gamePanel.requestFocusInWindow();
            }
        });

        quitButton.addActionListener(e -> viewModel.quitGame());
    }

    class GamePanel extends JPanel implements ActionListener {
        private GameViewModel vm;
        private Timer timer;
        private boolean gameEndHandled = false; // Flag untuk mencegah handling berganda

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
}
