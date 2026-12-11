import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import javax.sound.sampled.*;

public class SnakeGame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainContainer;
    private GamePanel gamePanel;

    private JLabel scoreLabel;
    private JLabel highScoreLabel;
    private JButton pauseBtn;
    private JComboBox<String> speedBox;
    private int highScore = 0;

    // Classic Dark & Neon Theme Colors
    private final Color BG_DARK = new Color(15, 18, 28);
    private final Color HUD_BG = new Color(22, 26, 40);
    private final Color NEON_GREEN = new Color(57, 255, 136);
    private final Color NEON_CYAN = new Color(0, 225, 255);
    private final Color NEON_PINK = new Color(255, 65, 125);
    private final Color NEON_AMBER = new Color(255, 195, 55);

    public SnakeGame() {
        setTitle("Snake Game: Classic Edition");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        mainContainer.add(createMenuScreen(), "MENU");
        mainContainer.add(createGameScreen(), "GAME");

        add(mainContainer);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ==========================================
    // INTRO / MAIN MENU SCREEN
    // ==========================================
    private JPanel createMenuScreen() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(BG_DARK);
        menu.setBorder(new EmptyBorder(65, 85, 65, 85));

        JLabel badgeLabel = new JLabel("CLASSIC ARCADE");
        badgeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        badgeLabel.setForeground(NEON_CYAN);
        badgeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("SNAKE GAME");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 46));
        titleLabel.setForeground(NEON_GREEN);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Eat the food and grow as long as you can!");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitleLabel.setForeground(Color.LIGHT_GRAY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel speedPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        speedPanel.setOpaque(false);
        speedPanel.setMaximumSize(new Dimension(260, 36));

        JLabel speedLbl = new JLabel("Speed:");
        speedLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        speedLbl.setForeground(new Color(180, 190, 215));

        speedBox = new JComboBox<>(new String[]{"Chill (Slow)", "Classic (Normal)", "Turbo (Fast)"});
        speedBox.setSelectedIndex(1);
        speedBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        speedBox.setFocusable(false);

        speedPanel.add(speedLbl);
        speedPanel.add(speedBox);

        JButton startBtn = createStyledButton("START GAME", new Color(38, 175, 110));
        startBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        startBtn.addActionListener(e -> launchGame());

        menu.add(Box.createVerticalGlue());
        menu.add(badgeLabel);
        menu.add(Box.createRigidArea(new Dimension(0, 4)));
        menu.add(titleLabel);
        menu.add(Box.createRigidArea(new Dimension(0, 8)));
        menu.add(subtitleLabel);
        menu.add(Box.createRigidArea(new Dimension(0, 24)));
        menu.add(speedPanel);
        menu.add(Box.createRigidArea(new Dimension(0, 24)));
        menu.add(startBtn);
        menu.add(Box.createVerticalGlue());

        JLabel controlsInfo = new JLabel("Move: [W A S D] / [ARROWS]   •   Pause: [P / SPACE]");
        controlsInfo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        controlsInfo.setForeground(new Color(160, 170, 195));
        controlsInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        menu.add(Box.createRigidArea(new Dimension(0, 24)));
        menu.add(controlsInfo);

        return menu;
    }

    // ==========================================
    // GAME SCREEN (TOP HUD + GAME PANEL)
    // ==========================================
    private JPanel createGameScreen() {
        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(HUD_BG);

        JPanel topHud = new JPanel(new BorderLayout(10, 10));
        topHud.setBackground(HUD_BG);
        topHud.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, NEON_CYAN),
            new EmptyBorder(10, 18, 10, 18)
        ));

        scoreLabel = new JLabel("SCORE: 0");
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        scoreLabel.setForeground(NEON_GREEN);

        JPanel centerBtns = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        centerBtns.setOpaque(false);

        pauseBtn = createSmallButton("Pause", new Color(180, 130, 30));
        pauseBtn.addActionListener(e -> gamePanel.togglePause());

        JButton restartBtn = createSmallButton("Restart", new Color(60, 75, 110));
        restartBtn.addActionListener(e -> gamePanel.startNewGame());

        JButton menuBtn = createSmallButton("Menu", new Color(195, 55, 90));
        menuBtn.addActionListener(e -> {
            gamePanel.stopGame();
            cardLayout.show(mainContainer, "MENU");
        });

        centerBtns.add(pauseBtn);
        centerBtns.add(restartBtn);
        centerBtns.add(menuBtn);

        highScoreLabel = new JLabel("BEST: 0");
        highScoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        highScoreLabel.setForeground(NEON_CYAN);
        highScoreLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        topHud.add(scoreLabel, BorderLayout.WEST);
        topHud.add(centerBtns, BorderLayout.CENTER);
        topHud.add(highScoreLabel, BorderLayout.EAST);

        gamePanel = new GamePanel();

        screen.add(topHud, BorderLayout.NORTH);
        screen.add(gamePanel, BorderLayout.CENTER);

        return screen;
    }

    private int getSelectedDelay() {
        int idx = speedBox.getSelectedIndex();
        if (idx == 0) return 210; // Chill
        if (idx == 2) return 110; // Turbo
        return 165;               // Classic
    }

    private void launchGame() {
        cardLayout.show(mainContainer, "GAME");
        gamePanel.startNewGame();
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 100), 2));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(230, 48));
        btn.setPreferredSize(new Dimension(230, 48));
        return btn;
    }

    private JButton createSmallButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setFocusable(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ==========================================
    // SOUND SYNTHESIZER (EAT SOUND EFFECT)
    // ==========================================
    private void playEatSound() {
        Thread soundThread = new Thread(() -> {
            try {
                float sampleRate = 44100;
                AudioFormat af = new AudioFormat(sampleRate, 8, 1, true, false);
                SourceDataLine sdl = AudioSystem.getSourceDataLine(af);
                sdl.open(af);
                sdl.start();

                int samples = (int) ((80 / 1000.0) * sampleRate);
                byte[] buf = new byte[samples];
                for (int i = 0; i < samples; i++) {
                    double freq = 600 + (i * 0.15);
                    double angle = i / (sampleRate / freq) * 2.0 * Math.PI;
                    buf[i] = (byte) (Math.sin(angle) * 55);
                }
                sdl.write(buf, 0, buf.length);
                sdl.drain();
                sdl.close();
            } catch (Exception ex) {
                // Ignore if audio is unavailable
            }
        });
        soundThread.setDaemon(true);
        soundThread.start();
    }

    // ==========================================
    // INNER CLASS: GAME PANEL (GRID & LOGIC)
    // ==========================================
    class GamePanel extends JPanel {
        private final int CELL_SIZE = 24;
        private final int GRID_COLS = 22;
        private final int GRID_ROWS = 22;
        private final int WIDTH = GRID_COLS * CELL_SIZE;
        private final int HEIGHT = GRID_ROWS * CELL_SIZE;

        // 2D Array para sa Map Grid (0 = Empty, 1 = Food)
        private int[][] grid = new int[GRID_ROWS][GRID_COLS];

        // 1D Arrays para sa coordinates ng katawan ng Snake
        private final int MAX_LENGTH = GRID_COLS * GRID_ROWS;
        private int[] snakeX = new int[MAX_LENGTH];
        private int[] snakeY = new int[MAX_LENGTH];
        private int snakeLength;

        private char direction = 'R'; // U, D, L, R
        private boolean directionChanged = false;
        private int gameSpeed = 165;
        private int score = 0;
        private boolean isRunning = false;
        private boolean isPaused = false;
        private boolean isGameOver = false;
        private Timer gameTimer;
        private Random rand = new Random();

        public GamePanel() {
            setPreferredSize(new Dimension(WIDTH, HEIGHT));
            setBackground(BG_DARK);
            setupKeyBindings();
            setupMouseClick();
        }

        private void setupKeyBindings() {
            InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
            ActionMap am = getActionMap();

            // 1D Arrays para sa Key Bindings
            String[] keys = {"UP", "W", "DOWN", "S", "LEFT", "A", "RIGHT", "D"};
            char[] dirs = {'U', 'U', 'D', 'D', 'L', 'L', 'R', 'R'};

            for (int i = 0; i < keys.length; i++) {
                String key = keys[i];
                char newDir = dirs[i];
                im.put(KeyStroke.getKeyStroke(key), "move_" + key);
                am.put("move_" + key, new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        changeDirection(newDir);
                    }
                });
            }

            // Pause / Resume shortcuts
            String[] pauseKeys = {"P", "SPACE"};
            for (String pKey : pauseKeys) {
                im.put(KeyStroke.getKeyStroke(pKey), "toggle_pause_" + pKey);
                am.put("toggle_pause_" + pKey, new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        togglePause();
                    }
                });
            }

            // Quick restart when Game Over
            im.put(KeyStroke.getKeyStroke("ENTER"), "quick_restart");
            am.put("quick_restart", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (isGameOver) {
                        startNewGame();
                    }
                }
            });
        }

        private void setupMouseClick() {
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (isGameOver) {
                        startNewGame();
                    }
                }
            });
        }

        public void togglePause() {
            if (!isRunning || isGameOver) return;
            isPaused = !isPaused;
            if (isPaused) {
                gameTimer.stop();
                pauseBtn.setText("Resume");
            } else {
                gameTimer.start();
                pauseBtn.setText("Pause");
            }
            repaint();
        }

        private void changeDirection(char newDir) {
            if (!isRunning || isPaused || isGameOver || directionChanged) return;

            if ((newDir == 'U' && direction != 'D') ||
                (newDir == 'D' && direction != 'U') ||
                (newDir == 'L' && direction != 'R') ||
                (newDir == 'R' && direction != 'L')) {
                direction = newDir;
                directionChanged = true;
            }
        }

        public void stopGame() {
            isRunning = false;
            isPaused = false;
            if (pauseBtn != null) pauseBtn.setText("Pause");
            if (gameTimer != null) gameTimer.stop();
        }

        public void startNewGame() {
            stopGame();
            isGameOver = false;
            gameSpeed = getSelectedDelay();

            // Nested for loop para i-clear ang 2D grid
            for (int r = 0; r < GRID_ROWS; r++) {
                for (int c = 0; c < GRID_COLS; c++) {
                    grid[r][c] = 0;
                }
            }

            // Initial Snake Position sa gitna
            snakeLength = 3;
            int startR = GRID_ROWS / 2;
            int startC = GRID_COLS / 2;
            for (int i = 0; i < snakeLength; i++) {
                snakeX[i] = startC - i;
                snakeY[i] = startR;
            }

            direction = 'R';
            directionChanged = false;
            score = 0;
            scoreLabel.setText("SCORE: 0");

            spawnFood();

            isRunning = true;
            gameTimer = new Timer(gameSpeed, e -> updateGame());
            gameTimer.start();
            repaint();
        }

        private void spawnFood() {
            // while loop para maghanap ng bakanteng cell para sa food
            while (true) {
                int r = rand.nextInt(GRID_ROWS);
                int c = rand.nextInt(GRID_COLS);

                if (grid[r][c] == 0 && !isSnakeAt(c, r)) {
                    grid[r][c] = 1; // 1 = Food
                    break;
                }
            }
        }

        private boolean isSnakeAt(int col, int row) {
            for (int i = 0; i < snakeLength; i++) {
                if (snakeX[i] == col && snakeY[i] == row) {
                    return true;
                }
            }
            return false;
        }

        private void updateGame() {
            if (!isRunning || isPaused) return;

            for (int i = snakeLength - 1; i > 0; i--) {
                snakeX[i] = snakeX[i - 1];
                snakeY[i] = snakeY[i - 1];
            }

            // MANDATORY STRUCTURE: switch statement (Movement)
            switch (direction) {
                case 'U':
                    snakeY[0]--;
                    break;
                case 'D':
                    snakeY[0]++;
                    break;
                case 'L':
                    snakeX[0]--;
                    break;
                case 'R':
                    snakeX[0]++;
                    break;
            }
            directionChanged = false;

            int headX = snakeX[0];
            int headY = snakeY[0];

            // Wall collision
            if (headX < 0 || headX >= GRID_COLS || headY < 0 || headY >= GRID_ROWS) {
                triggerGameOver();
                return;
            }

            // Self collision
            for (int i = 1; i < snakeLength; i++) {
                if (headX == snakeX[i] && headY == snakeY[i]) {
                    triggerGameOver();
                    return;
                }
            }

            // Food check gamit ang 2D array
            if (grid[headY][headX] == 1) {
                grid[headY][headX] = 0;
                snakeLength++;
                score += 10;
                scoreLabel.setText("SCORE: " + score);
                playEatSound();

                if (score > highScore) {
                    highScore = score;
                    highScoreLabel.setText("BEST: " + highScore);
                }

                spawnFood();
            }

            repaint();
        }

        private void triggerGameOver() {
            stopGame();
            isGameOver = true;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Grid Lines
            g2.setColor(new Color(28, 34, 52));
            for (int r = 0; r <= GRID_ROWS; r++) {
                g2.drawLine(0, r * CELL_SIZE, WIDTH, r * CELL_SIZE);
            }
            for (int c = 0; c <= GRID_COLS; c++) {
                g2.drawLine(c * CELL_SIZE, 0, c * CELL_SIZE, HEIGHT);
            }

            // Draw Food mula sa 2D Array
            for (int r = 0; r < GRID_ROWS; r++) {
                for (int c = 0; c < GRID_COLS; c++) {
                    if (grid[r][c] == 1) {
                        int fx = c * CELL_SIZE;
                        int fy = r * CELL_SIZE;
                        g2.setColor(new Color(255, 65, 125, 60));
                        g2.fillOval(fx + 1, fy + 1, CELL_SIZE - 2, CELL_SIZE - 2);
                        g2.setColor(NEON_PINK);
                        g2.fillOval(fx + 5, fy + 5, CELL_SIZE - 10, CELL_SIZE - 10);
                    }
                }
            }

            // Draw Snake mula sa 1D Arrays
            for (int i = 0; i < snakeLength; i++) {
                int sx = snakeX[i] * CELL_SIZE;
                int sy = snakeY[i] * CELL_SIZE;

                if (i == 0) {
                    g2.setColor(NEON_CYAN); // Head
                    g2.fillRoundRect(sx + 1, sy + 1, CELL_SIZE - 2, CELL_SIZE - 2, 9, 9);

                    // Eyes
                    g2.setColor(BG_DARK);
                    g2.fillOval(sx + 6, sy + 6, 4, 4);
                    g2.fillOval(sx + 14, sy + 6, 4, 4);
                } else {
                    g2.setColor(NEON_GREEN); // Body
                    g2.fillRoundRect(sx + 2, sy + 2, CELL_SIZE - 4, CELL_SIZE - 4, 8, 8);
                }
            }

            // Pause Overlay
            if (isPaused) {
                drawOverlay(g2, "PAUSED", NEON_AMBER, "Press [P] or [SPACE] to resume");
            }

            // Game Over Overlay
            if (isGameOver) {
                drawOverlay(
                    g2,
                    "GAME OVER",
                    NEON_PINK,
                    "Score: " + score + "  •  Best: " + highScore + "  •  Click or [ENTER] to retry"
                );
            }
        }

        private void drawOverlay(Graphics2D g2, String title, Color titleColor, String subtext) {
            g2.setColor(new Color(10, 12, 20, 185));
            g2.fillRect(0, 0, WIDTH, HEIGHT);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 34));
            g2.setColor(titleColor);
            FontMetrics fmTitle = g2.getFontMetrics();
            int tx = (WIDTH - fmTitle.stringWidth(title)) / 2;
            int ty = HEIGHT / 2 - 8;
            g2.drawString(title, tx, ty);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            g2.setColor(Color.WHITE);
            FontMetrics fmSub = g2.getFontMetrics();
            int sx = (WIDTH - fmSub.stringWidth(subtext)) / 2;
            int sy = HEIGHT / 2 + 24;
            g2.drawString(subtext, sx, sy);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SnakeGame());
    }
}