import javax.sound.sampled.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.Timer;

public class MLPSnakeGame extends JFrame {

    public MLPSnakeGame() {
        setTitle("My Little Pony - Magic Collect Adventure");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        GamePanel panel = new GamePanel();
        add(panel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MLPSnakeGame::new);
    }

    static class PonyStage {
        final String name;
        final String imageFile;
        final String itemFile;
        final String bgFile;
        final String[] soundKeys;
        final Color bgTop;
        final Color bgBottom;
        final Color accent;
        final Color trailColor;
        final Color decorColor;
        final String[] obstacleTypes;
        final String decorType;
        final boolean hasSuddenHoles;

        PonyStage(String name, String imageFile, String itemFile, String bgFile, String[] soundKeys,
                  Color bgTop, Color bgBottom, Color accent,
                  Color trailColor, Color decorColor, String[] obstacleTypes,
                  String decorType, boolean hasSuddenHoles) {
            this.name = name;
            this.imageFile = imageFile;
            this.itemFile = itemFile;
            this.bgFile = bgFile;
            this.soundKeys = soundKeys;
            this.bgTop = bgTop;
            this.bgBottom = bgBottom;
            this.accent = accent;
            this.trailColor = trailColor;
            this.decorColor = decorColor;
            this.obstacleTypes = obstacleTypes;
            this.decorType = decorType;
            this.hasSuddenHoles = hasSuddenHoles;
        }
    }

    static class Obstacle {
        Point pos;
        String type;
        boolean isHole;

        Obstacle(Point pos, String type, boolean isHole) {
            this.pos = pos;
            this.type = type;
            this.isHole = isHole;
        }
    }

    enum Difficulty {
        BEGINNER("Beginner", 230, 6, 5),
        INTERMEDIATE("Intermediate", 175, 6, 7),
        ADVANCED("Advanced", 135, 10, 10);

        final String label;
        final int delayMs;
        final int itemsPerStage;
        final int obstacleCount;

        Difficulty(String label, int delayMs, int itemsPerStage, int obstacleCount) {
            this.label = label;
            this.delayMs = delayMs;
            this.itemsPerStage = itemsPerStage;
            this.obstacleCount = obstacleCount;
        }
    }

    static class Decor {
        float x, y, size, speed, phase;
        Decor(float x, float y, float size, float speed, float phase) {
            this.x = x; this.y = y; this.size = size; this.speed = speed; this.phase = phase;
        }
    }

    static class GamePanel extends JPanel implements ActionListener, KeyListener {

        static final int TILE = 52;
        static final int COLS = 22;
        static final int ROWS = 12;
        static final int HUD_H = 86;
        static final int WIDTH = COLS * TILE;
        static final int HEIGHT = ROWS * TILE + HUD_H;

        static final String HIGH_SCORE_FILE = "highscore.txt";
        static final String HISTORY_FILE = "history.txt";

        static final String DESKTOP_BASE = System.getProperty("user.home") + File.separator + "Desktop" + File.separator + "MLPSnakeGame" + File.separator;

        static final String[] SEARCH_DIRS = {
            "",
            "Background/",
            "collecting/",
            "ponies/",
            "sounds/",
            "traps and obstacles/",
            "assets/",
            DESKTOP_BASE,
            DESKTOP_BASE + "Background" + File.separator,
            DESKTOP_BASE + "collecting" + File.separator,
            DESKTOP_BASE + "ponies" + File.separator,
            DESKTOP_BASE + "sounds" + File.separator,
            DESKTOP_BASE + "traps and obstacles" + File.separator,
            DESKTOP_BASE + "assets" + File.separator
        };

        enum State { MENU, HISTORY, PLAYING, TRANSITION, PAUSED, GAME_OVER }
        State state = State.MENU;
        Difficulty difficulty = Difficulty.BEGINNER;

        final PonyStage[] stages = {
            new PonyStage("Pinkie Pie", "pinkie", "cupcake", "bg_pinkie",
                new String[]{"lets-eat-all-the-cake", "pinkie"},
                Color.decode("#F8BBD0"), Color.decode("#F48FB1"),
                Color.decode("#C2185B"), Color.decode("#EC407A"), Color.decode("#81D4FA"),
                new String[]{"candle", "cannon"}, "confetti", false),

            new PonyStage("Fluttershy", "fluttershy", "bunny", "bg_fluttershy",
                new String[]{"Fluttershy - I'd like to be a tree", "fluttershy"},
                Color.decode("#FFF9C4"), Color.decode("#F8BBD0"),
                Color.decode("#EC407A"), Color.decode("#F48FB1"), Color.decode("#F8BBD0"),
                new String[]{"log", "trap"}, "hearts", false),

            new PonyStage("Rarity", "rarity", "gem", "bg_rarity",
                new String[]{"Rarity - I look fabulous!", "rarity"},
                Color.decode("#EFF1F5"), Color.decode("#DCE2E8"),
                Color.decode("#5C519E"), Color.decode("#7CCAEF"), Color.decode("#754388"),
                new String[]{"scissors"}, "diamonds", false),

            new PonyStage("Applejack", "applejack", "apple", "bg_applejack",
                new String[]{"Applejack - Yee-haw", "applejack"},
                Color.decode("#FFF5B8"), Color.decode("#F8B568"),
                Color.decode("#D86320"), Color.decode("#4CAF50"), Color.decode("#E53935"),
                new String[]{"log", "rotten_apple"}, "leaves", false),

            new PonyStage("Rainbow Dash", "rainbow", "cloud", "bg_rainbow",
                new String[]{"its-time-to-be-awesome", "rainbow"},
                Color.decode("#AEE4FF"), Color.decode("#6DB5E8"),
                Color.decode("#D32F2F"), Color.decode("#FDD835"), Color.decode("#FFFFFF"),
                new String[]{"lightning", "dark_cloud"}, "clouds", false),

            new PonyStage("Twilight Sparkle", "twilight", "book", "bg_twilight",
                new String[]{"lets-read-some-books", "twilight"},
                Color.decode("#D3BDDF"), Color.decode("#A783C3"),
                Color.decode("#6D248D"), Color.decode("#E33A8D"), Color.decode("#FF509C"),
                new String[]{"bookshelf", "dark_magic"}, "sparkles", true),

            new PonyStage("Princess Cadance", "cadance", "heart", "bg_cadance",
                new String[]{"i-want-love-to-fill-all-the-world", "cadance"},
                Color.decode("#F8C8DC"), Color.decode("#E0A8E8"),
                Color.decode("#C85A9E"), Color.decode("#F28CC8"), Color.decode("#FFF3B0"),
                new String[]{"changeling", "chrysalis"}, "hearts", true),

            new PonyStage("Princess Luna", "luna", "moon_star", "bg_luna",
                new String[]{"our-nightmares-reflect-a-reality-we-are-afraid-to-face", "luna"},
                Color.decode("#161D3F"), Color.decode("#363B6C"),
                Color.decode("#8159CE"), Color.decode("#2F55C3"), Color.decode("#ADFCF3"),
                new String[]{"black_moon", "dark_magic"}, "stars", true),

            new PonyStage("Princess Celestia", "celestia", "sun_star", "bg_celestia",
                new String[]{"friendship-is-an-invincible-magic", "celestia"},
                Color.decode("#FCE4EC"), Color.decode("#FFF5C0"),
                Color.decode("#4DB6AC"), Color.decode("#90CAF9"), Color.decode("#CE93D8"),
                new String[]{"changeling", "villain"}, "sunrays", true)
        };

        final Map<String, BufferedImage> spriteCache = new HashMap<>();
        final Map<String, BufferedImage> rawCache = new HashMap<>();
        final Map<String, BufferedImage> bgCache = new HashMap<>();
        final Random rand = new Random();
        final List<Decor> decors = new ArrayList<>();

        List<Point> snake = new ArrayList<>();
        List<Obstacle> obstacles = new ArrayList<>();
        List<Integer> scoreHistory = new ArrayList<>();
        Point food = new Point(10, 6);
        Point coinPos = null;

        int dx = 1, dy = 0;
        int nextDx = 1, nextDy = 0;
        int stageIndex = 0;
        int stageCollected = 0;
        int score = 0;
        int highScore = 0;
        int coins = 10;
        int reviveCost = 10;
        int stepCounter = 0;
        float animTick = 0f;

        boolean musicMuted = false;
        boolean sfxMuted = false;

        Clip bgmClip;
        Timer gameTimer;
        Timer animTimer;

        Rectangle btnBeginner, btnIntermediate, btnAdvanced, btnPlay, btnHistory;
        Rectangle btnHistoryClose;
        Rectangle btnMenu, btnMusic, btnSfx;
        Rectangle btnContinue, btnRestart;

        GamePanel() {
            setPreferredSize(new Dimension(WIDTH, HEIGHT));
            setFocusable(true);
            addKeyListener(this);
            highScore = loadHighScore();
            loadHistory();

            for (int i = 0; i < 30; i++) {
                decors.add(new Decor(
                    rand.nextFloat() * WIDTH,
                    rand.nextFloat() * (ROWS * TILE),
                    11 + rand.nextFloat() * 14,
                    0.35f + rand.nextFloat() * 0.65f,
                    rand.nextFloat() * 6.28f
                ));
            }

            btnBeginner = new Rectangle(WIDTH / 2 - 255, 310, 150, 126);
            btnIntermediate = new Rectangle(WIDTH / 2 - 75, 310, 150, 126);
            btnAdvanced = new Rectangle(WIDTH / 2 + 105, 310, 150, 126);
            btnPlay = new Rectangle(WIDTH / 2 - 190, 456, 180, 152);
            btnHistory = new Rectangle(WIDTH / 2 + 20, 456, 180, 152);
            btnHistoryClose = new Rectangle(WIDTH / 2 - 75, HEIGHT - 150, 150, 44);

            btnMenu = new Rectangle(WIDTH / 2 - 185, 23, 88, 40);
            btnMusic = new Rectangle(WIDTH / 2 - 87, 23, 112, 40);
            btnSfx = new Rectangle(WIDTH / 2 + 35, 23, 100, 40);

            btnContinue = new Rectangle(WIDTH / 2 - 210, ROWS * TILE / 2 + 40, 195, 50);
            btnRestart = new Rectangle(WIDTH / 2 + 15, ROWS * TILE / 2 + 40, 195, 50);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    Point p = e.getPoint();
                    if (state == State.MENU) {
                        if (btnBeginner.contains(p)) {
                            difficulty = Difficulty.BEGINNER;
                            playClickSound();
                        } else if (btnIntermediate.contains(p)) {
                            difficulty = Difficulty.INTERMEDIATE;
                            playClickSound();
                        } else if (btnAdvanced.contains(p)) {
                            difficulty = Difficulty.ADVANCED;
                            playClickSound();
                        } else if (btnPlay.contains(p)) {
                            playClickSound();
                            startGame();
                        } else if (btnHistory.contains(p)) {
                            playClickSound();
                            state = State.HISTORY;
                        }
                        repaint();
                    } else if (state == State.HISTORY) {
                        if (btnHistoryClose.contains(p)) {
                            playClickSound();
                            state = State.MENU;
                            repaint();
                        }
                    } else if (state == State.TRANSITION) {
                        playClickSound();
                        startPlayingFromTransition();
                    } else if (state == State.GAME_OVER) {
                        Point boardP = new Point(p.x, p.y - HUD_H);
                        if (btnContinue.contains(boardP) && coins >= reviveCost) {
                            playClickSound();
                            continueAfterGameOver();
                        } else if (btnRestart.contains(boardP)) {
                            playClickSound();
                            startGame();
                        } else if (btnMenu.contains(p)) {
                            playClickSound();
                            goToMenu();
                        } else if (btnMusic.contains(p)) {
                            playClickSound();
                            toggleMusicMute();
                        } else if (btnSfx.contains(p)) {
                            toggleSfxMute();
                        }
                    } else {
                        if (btnMenu.contains(p)) {
                            playClickSound();
                            goToMenu();
                        } else if (btnMusic.contains(p)) {
                            playClickSound();
                            toggleMusicMute();
                        } else if (btnSfx.contains(p)) {
                            toggleSfxMute();
                        }
                    }
                }
            });

            gameTimer = new Timer(difficulty.delayMs, this);
            animTimer = new Timer(40, e -> {
                animTick += 0.06f;
                for (Decor d : decors) {
                    d.y -= d.speed;
                    if (d.y < -30) {
                        d.y = ROWS * TILE + 30;
                        d.x = rand.nextFloat() * WIDTH;
                    }
                }
                repaint();
            });
            animTimer.start();

            startBgm();
        }

        void goToMenu() {
            gameTimer.stop();
            state = State.MENU;
            repaint();
        }

        void toggleMusicMute() {
            musicMuted = !musicMuted;
            if (bgmClip != null) {
                if (musicMuted) bgmClip.stop();
                else bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
            }
            repaint();
        }

        void toggleSfxMute() {
            sfxMuted = !sfxMuted;
            if (!sfxMuted) playClickSound();
            repaint();
        }

        void startPlayingFromTransition() {
            if (state == State.TRANSITION) {
                state = State.PLAYING;
                gameTimer.start();
                repaint();
            }
        }

        void startGame() {
            score = 0;
            stageIndex = 0;
            stageCollected = 0;
            stepCounter = 0;
            reviveCost = 10;
            dx = 1; dy = 0;
            nextDx = 1; nextDy = 0;

            snake.clear();
            int startX = 5, startY = ROWS / 2;
            snake.add(new Point(startX, startY));
            snake.add(new Point(startX - 1, startY));
            snake.add(new Point(startX - 2, startY));

            generateObstacles();
            spawnFood();
            maybeSpawnCoin();

            gameTimer.setDelay(difficulty.delayMs);
            gameTimer.stop();
            state = State.TRANSITION;
            playAnySound(currentStage().soundKeys);
            repaint();
        }

        void continueAfterGameOver() {
            coins -= reviveCost;
            reviveCost += 5;

            int len = Math.max(3, snake.size());
            snake.clear();
            int startX = 5, startY = ROWS / 2;
            dx = 1; dy = 0;
            nextDx = 1; nextDy = 0;
            for (int i = 0; i < len; i++) {
                snake.add(new Point(Math.max(0, startX - i), startY));
            }
            obstacles.removeIf(o -> Math.abs(o.pos.x - startX) <= 3 && Math.abs(o.pos.y - startY) <= 2);
            state = State.PLAYING;
            gameTimer.start();
            repaint();
        }

        PonyStage currentStage() {
            return stages[Math.min(stageIndex, stages.length - 1)];
        }

        boolean hasObstacleAt(Point p) {
            for (Obstacle o : obstacles) {
                if (o.pos.equals(p)) return true;
            }
            return false;
        }

        void generateObstacles() {
            obstacles.clear();
            PonyStage st = currentStage();
            Point head = snake.get(0);
            int target = Math.max(difficulty.obstacleCount, st.obstacleTypes.length);
            int attempts = 0;
            int idx = 0;

            while (obstacles.size() < target && attempts < 500) {
                attempts++;
                int x = rand.nextInt(COLS);
                int y = rand.nextInt(ROWS);
                Point p = new Point(x, y);

                if (Math.abs(x - head.x) <= 3 && Math.abs(y - head.y) <= 2) continue;
                if (snake.contains(p) || hasObstacleAt(p)) continue;

                String type = (idx < st.obstacleTypes.length)
                    ? st.obstacleTypes[idx++]
                    : st.obstacleTypes[rand.nextInt(st.obstacleTypes.length)];
                obstacles.add(new Obstacle(p, type, false));
            }
        }

        void maybeSpawnCoin() {
            coinPos = null;
            if ((stageIndex + 1) % 2 == 0 || (stageIndex + 1) % 3 == 0) {
                int attempts = 0;
                while (attempts < 300) {
                    attempts++;
                    int x = rand.nextInt(COLS);
                    int y = rand.nextInt(ROWS);
                    Point p = new Point(x, y);
                    if (!snake.contains(p) && !hasObstacleAt(p) && !p.equals(food)) {
                        coinPos = p;
                        return;
                    }
                }
            }
        }

        void maybeSpawnSuddenHole(Point head) {
            if (!currentStage().hasSuddenHoles) return;
            stepCounter++;
            if (stepCounter % 14 != 0) return;

            int hx = head.x + dx * 6;
            int hy = head.y + dy * 6;
            if (hx < 0 || hx >= COLS || hy < 0 || hy >= ROWS) return;
            Point holePos = new Point(hx, hy);
            if (snake.contains(holePos) || holePos.equals(food) || hasObstacleAt(holePos)) return;

            obstacles.removeIf(o -> o.isHole);
            obstacles.add(new Obstacle(holePos, "hole", true));
            playAnySound(new String[]{"gargamel10-teleport-game-sound-effect-3792", "hole"});
        }

        void spawnFood() {
            int attempts = 0;
            while (attempts < 450) {
                attempts++;
                int x = rand.nextInt(COLS);
                int y = rand.nextInt(ROWS);
                Point p = new Point(x, y);
                if (!snake.contains(p) && !hasObstacleAt(p)) {
                    food = p;
                    return;
                }
            }
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (state != State.PLAYING) return;

            dx = nextDx;
            dy = nextDy;

            Point head = snake.get(0);
            Point newHead = new Point(head.x + dx, head.y + dy);

            if (newHead.x < 0 || newHead.x >= COLS || newHead.y < 0 || newHead.y >= ROWS
                    || hasObstacleAt(newHead) || snake.contains(newHead)) {
                gameOver();
                return;
            }

            snake.add(0, newHead);
            maybeSpawnSuddenHole(newHead);

            if (coinPos != null && newHead.equals(coinPos)) {
                coins += 5;
                coinPos = null;
                playAnySound(new String[]{"chisper-sparkle-burst-645301", "eat"});
            }

            if (newHead.equals(food)) {
                score += 10;
                stageCollected++;
                if (score > highScore) {
                    highScore = score;
                    saveHighScore(highScore);
                }
                playAnySound(new String[]{"chisper-sparkle-burst-645301", "eat"});

                if (stageIndex < stages.length - 1 && stageCollected >= difficulty.itemsPerStage) {
                    stageIndex++;
                    stageCollected = 0;
                    stepCounter = 0;
                    int newDelay = Math.max(95, gameTimer.getDelay() - 5);
                    gameTimer.setDelay(newDelay);
                    generateObstacles();
                    spawnFood();
                    maybeSpawnCoin();
                    gameTimer.stop();
                    state = State.TRANSITION;
                    playAnySound(currentStage().soundKeys);
                    repaint();
                    return;
                }

                spawnFood();
            } else {
                snake.remove(snake.size() - 1);
            }
        }

        void gameOver() {
            state = State.GAME_OVER;
            gameTimer.stop();
            addScoreToHistory(score);
            playAnySound(new String[]{"alphix-game-over-417465", "gameover"});
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            if (state == State.MENU) {
                drawMenu(g2);
                return;
            }
            if (state == State.HISTORY) {
                drawHistoryScreen(g2);
                return;
            }

            PonyStage st = currentStage();
            drawHud(g2, st);

            g2.translate(0, HUD_H);
            drawBoard(g2, st);
            drawObstacles(g2, st);
            drawFood(g2, st);
            if (coinPos != null) drawCoin(g2, coinPos);
            drawSnake(g2, st);

            if (state == State.PAUSED) {
                drawOverlay(g2, "PAUSED", "Press SPACE or P to Resume", new Color(25, 15, 40, 150));
            } else if (state == State.TRANSITION) {
                drawTransitionBanner(g2, st);
            } else if (state == State.GAME_OVER) {
                drawGameOverOverlay(g2);
            }
        }

        void drawGameOverOverlay(Graphics2D g2) {
            g2.setColor(new Color(35, 10, 50, 185));
            g2.fillRect(0, 0, WIDTH, ROWS * TILE);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Georgia", Font.BOLD, 46));
            drawCenteredString(g2, "GAME OVER", WIDTH / 2, ROWS * TILE / 2 - 42);

            g2.setFont(new Font("SansSerif", Font.BOLD, 20));
            drawCenteredString(g2, "Score: " + score + "  |  Best: " + highScore + "  |  Coins: " + coins,
                WIDTH / 2, ROWS * TILE / 2 + 4);

            boolean canContinue = coins >= reviveCost;
            drawGlossyButton(g2, btnContinue, "Continue (" + reviveCost + " coins)",
                canContinue ? new Color(76, 175, 80) : new Color(110, 110, 110), canContinue, 20, 14);
            drawGlossyButton(g2, btnRestart, "Restart Game",
                Color.decode("#E33A8D"), true, 20, 15);
        }

        void drawCoin(Graphics2D g2, Point p) {
            int x = p.x * TILE;
            int y = p.y * TILE;
            BufferedImage coinImg = loadSprite("coin");
            if (coinImg != null) {
                g2.drawImage(coinImg, x + 6, y + 6, TILE - 12, TILE - 12, null);
                return;
            }
            float pulse = (float) Math.sin(animTick * 2.2) * 2f;
            int pad = (int) (8 - pulse);
            g2.setColor(new Color(255, 215, 0));
            g2.fillOval(x + pad, y + pad, TILE - pad * 2, TILE - pad * 2);
            g2.setColor(new Color(205, 145, 0));
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawOval(x + pad, y + pad, TILE - pad * 2, TILE - pad * 2);
            g2.setColor(new Color(140, 90, 0));
            g2.setFont(new Font("SansSerif", Font.BOLD, 16));
            drawCenteredString(g2, "$", x + TILE / 2, y + TILE / 2 + 6);
        }

        Shape createHeartShape(double x, double y, double w, double h) {
            Path2D.Double path = new Path2D.Double();
            double cx = x + w / 2.0;
            path.moveTo(cx, y + h * 0.25);
            path.curveTo(x + w * 0.26, y - h * 0.10, x - w * 0.08, y + h * 0.30, cx, y + h * 0.94);
            path.curveTo(x + w * 1.08, y + h * 0.30, x + w * 0.74, y - h * 0.10, cx, y + h * 0.25);
            path.closePath();
            return path;
        }

        void drawGlossyHeartButton(Graphics2D g2, Rectangle r, String text, Color baseColor, boolean highlighted, int fontSize) {
            Shape heart = createHeartShape(r.x, r.y, r.width, r.height);
            double cx = r.x + r.width / 2.0;

            Shape shadow = createHeartShape(r.x + 2, r.y + 7, r.width, r.height);
            g2.setColor(new Color(35, 8, 50, 85));
            g2.fill(shadow);

            RadialGradientPaint rgp = new RadialGradientPaint(
                new Point2D.Float((float)(r.x + r.width * 0.35), (float)(r.y + r.height * 0.28)),
                (float)(r.width * 0.80),
                new float[]{0f, 0.45f, 0.85f, 1f},
                new Color[]{
                    new Color(255, 255, 255, 235),
                    baseColor.brighter(),
                    baseColor,
                    baseColor.darker().darker()
                }
            );
            g2.setPaint(rgp);
            g2.fill(heart);

            Shape oldClip = g2.getClip();
            g2.setClip(heart);

            Path2D topFacet = new Path2D.Double();
            topFacet.moveTo(cx, r.y + r.height * 0.26);
            topFacet.lineTo(r.x + r.width * 0.14, r.y + r.height * 0.36);
            topFacet.lineTo(cx, r.y + r.height * 0.62);
            topFacet.lineTo(r.x + r.width * 0.86, r.y + r.height * 0.36);
            topFacet.closePath();
            g2.setColor(new Color(255, 255, 255, 65));
            g2.fill(topFacet);

            Path2D rightFacet = new Path2D.Double();
            rightFacet.moveTo(cx, r.y + r.height * 0.62);
            rightFacet.lineTo(r.x + r.width * 0.86, r.y + r.height * 0.36);
            rightFacet.lineTo(cx, r.y + r.height * 0.94);
            rightFacet.closePath();
            g2.setColor(new Color(0, 0, 0, 45));
            g2.fill(rightFacet);

            g2.setColor(new Color(255, 255, 255, 190));
            g2.fillOval(r.x + (int)(r.width * 0.18), r.y + (int)(r.height * 0.10),
                        (int)(r.width * 0.24), (int)(r.height * 0.13));
            g2.setColor(new Color(255, 255, 255, 130));
            g2.fillOval(r.x + (int)(r.width * 0.60), r.y + (int)(r.height * 0.12),
                        (int)(r.width * 0.18), (int)(r.height * 0.09));

            g2.setColor(new Color(255, 255, 255, 220));
            drawStar(g2, (float)(r.x + r.width * 0.27), (float)(r.y + r.height * 0.20), 6.5f);

            g2.setClip(oldClip);

            g2.setColor(highlighted ? Color.WHITE : new Color(255, 255, 255, 210));
            g2.setStroke(new BasicStroke(highlighted ? 3.5f : 2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(heart);

            g2.setFont(new Font("SansSerif", Font.BOLD, fontSize));
            int textY = r.y + (int)(r.height * 0.54);
            g2.setColor(new Color(0, 0, 0, 120));
            drawCenteredString(g2, text, (int)cx + 1, textY + 2);
            g2.setColor(Color.WHITE);
            drawCenteredString(g2, text, (int)cx, textY);
        }

        void drawGlossyButton(Graphics2D g2, Rectangle r, String text, Color baseColor, boolean highlighted, int radius, int fontSize) {
            GradientPaint gp = new GradientPaint(r.x, r.y, baseColor.brighter(),
                    r.x, r.y + r.height, baseColor.darker());
            g2.setPaint(gp);
            g2.fillRoundRect(r.x, r.y, r.width, r.height, radius, radius);

            Shape oldClip = g2.getClip();
            g2.setClip(new RoundRectangle2D.Float(r.x, r.y, r.width, r.height, radius, radius));
            GradientPaint gloss = new GradientPaint(r.x, r.y, new Color(255, 255, 255, 150),
                    r.x, r.y + r.height / 2f, new Color(255, 255, 255, 25));
            g2.setPaint(gloss);
            g2.fillRect(r.x, r.y, r.width, r.height / 2);
            g2.setClip(oldClip);

            g2.setColor(highlighted ? Color.WHITE : new Color(255, 255, 255, 180));
            g2.setStroke(new BasicStroke(highlighted ? 3f : 1.8f));
            g2.drawRoundRect(r.x, r.y, r.width, r.height, radius, radius);

            g2.setFont(new Font("SansSerif", Font.BOLD, fontSize));
            g2.setColor(new Color(0, 0, 0, 75));
            drawCenteredString(g2, text, r.x + r.width / 2 + 1, r.y + r.height / 2 + fontSize / 3 + 2);
            g2.setColor(Color.WHITE);
            drawCenteredString(g2, text, r.x + r.width / 2, r.y + r.height / 2 + fontSize / 3 + 1);
        }

        void drawMenu(Graphics2D g2) {
            GradientPaint gp = new GradientPaint(0, 0, Color.decode("#F8C8DC"),
                    WIDTH, HEIGHT, Color.decode("#C89BD9"));
            g2.setPaint(gp);
            g2.fillRect(0, 0, WIDTH, HEIGHT);

            BufferedImage menuBg = loadBgImage("bg_menu");
            if (menuBg != null) {
                Composite old = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
                g2.drawImage(menuBg, 0, 0, WIDTH, HEIGHT, null);
                g2.setComposite(old);
            }

            g2.setColor(new Color(255, 255, 255, 165));
            for (Decor d : decors) {
                drawStar(g2, d.x, d.y % HEIGHT, d.size * 0.95f);
            }

            g2.setColor(Color.decode("#6D248D"));
            g2.setStroke(new BasicStroke(6));
            g2.drawRoundRect(16, 16, WIDTH - 32, HEIGHT - 32, 28, 28);

            BufferedImage logo = loadSprite("logo");
            if (logo != null) {
                int targetH = 150;
                int targetW = (int) ((double) logo.getWidth() / logo.getHeight() * targetH);
                if (targetW > 380) {
                    targetW = 380;
                    targetH = (int) ((double) logo.getHeight() / logo.getWidth() * targetW);
                }
                g2.drawImage(logo, WIDTH / 2 - targetW / 2, 24, targetW, targetH, null);
            } else {
                g2.setFont(new Font("Georgia", Font.BOLD | Font.ITALIC, 60));
                g2.setColor(Color.decode("#6D248D"));
                drawCenteredString(g2, "My Little Pony", WIDTH / 2, 138);
            }

            g2.setFont(new Font("Georgia", Font.BOLD, 30));
            g2.setColor(Color.decode("#C2185B"));
            drawCenteredString(g2, "Magic Collect Adventure", WIDTH / 2, 204);

            g2.setFont(new Font("SansSerif", Font.BOLD, 18));
            g2.setColor(Color.decode("#324480"));
            drawCenteredString(g2, "High Score: " + highScore + "   •   Coins: " + coins, WIDTH / 2, 248);
            drawCenteredString(g2, "Choose Difficulty:", WIDTH / 2, 286);

            drawGlossyHeartButton(g2, btnBeginner, "Beginner",
                difficulty == Difficulty.BEGINNER ? new Color(67, 160, 71) : new Color(130, 190, 135),
                difficulty == Difficulty.BEGINNER, 15);
            drawGlossyHeartButton(g2, btnIntermediate, "Intermediate",
                difficulty == Difficulty.INTERMEDIATE ? new Color(251, 140, 0) : new Color(225, 180, 120),
                difficulty == Difficulty.INTERMEDIATE, 14);
            drawGlossyHeartButton(g2, btnAdvanced, "Advanced",
                difficulty == Difficulty.ADVANCED ? new Color(229, 57, 53) : new Color(215, 130, 140),
                difficulty == Difficulty.ADVANCED, 15);

            drawGlossyHeartButton(g2, btnPlay, "PLAY", Color.decode("#E33A8D"), true, 24);
            drawGlossyHeartButton(g2, btnHistory, "History", Color.decode("#7E57C2"), false, 20);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
            g2.setColor(Color.decode("#2F1640"));
            drawCenteredString(g2, "Arrow Keys / WASD move  •  SPACE/P pause  •  M music  •  S sfx  •  R restart  •  ESC menu", WIDTH / 2, HEIGHT - 34);
        }

        void drawHistoryScreen(Graphics2D g2) {
            drawMenu(g2);
            g2.setColor(new Color(30, 10, 45, 185));
            g2.fillRect(0, 0, WIDTH, HEIGHT);

            int bw = 460, bh = 470;
            int bx = WIDTH / 2 - bw / 2;
            int by = HEIGHT / 2 - bh / 2;

            g2.setColor(Color.WHITE);
            g2.fillRoundRect(bx, by, bw, bh, 28, 28);
            g2.setColor(Color.decode("#7E57C2"));
            g2.setStroke(new BasicStroke(5));
            g2.drawRoundRect(bx, by, bw, bh, 28, 28);

            g2.setFont(new Font("Georgia", Font.BOLD, 30));
            g2.setColor(Color.decode("#6D248D"));
            drawCenteredString(g2, "Last 10 Scores", WIDTH / 2, by + 50);

            g2.setFont(new Font("SansSerif", Font.BOLD, 18));
            if (scoreHistory.isEmpty()) {
                g2.setColor(Color.GRAY);
                drawCenteredString(g2, "No games played yet!", WIDTH / 2, by + 200);
            } else {
                int y = by + 95;
                for (int i = 0; i < scoreHistory.size(); i++) {
                    g2.setColor(i == 0 ? Color.decode("#C2185B") : Color.decode("#324480"));
                    drawCenteredString(g2, (i + 1) + ".   " + scoreHistory.get(i) + " pts", WIDTH / 2, y);
                    y += 30;
                }
            }

            drawGlossyButton(g2, btnHistoryClose, "Close", Color.decode("#E33A8D"), true, 22, 16);
        }

        void drawHud(Graphics2D g2, PonyStage st) {
            GradientPaint gp = new GradientPaint(0, 0, st.bgTop, WIDTH, HUD_H, st.accent);
            g2.setPaint(gp);
            g2.fillRect(0, 0, WIDTH, HUD_H);

            g2.setColor(new Color(255, 255, 255, 110));
            g2.setStroke(new BasicStroke(3));
            g2.drawLine(0, HUD_H - 2, WIDTH, HUD_H - 2);

            BufferedImage ponyImg = loadRawSprite(st.imageFile);
            int frameSize = 68;
            int frameX = 16;
            int frameY = (HUD_H - frameSize) / 2;

            g2.setColor(Color.WHITE);
            g2.fillOval(frameX - 3, frameY - 3, frameSize + 6, frameSize + 6);
            if (ponyImg != null) {
                drawCircularImage(g2, ponyImg, frameX, frameY, frameSize, st.accent.darker());
            } else {
                g2.setColor(st.accent);
                g2.fillOval(frameX, frameY, frameSize, frameSize);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Georgia", Font.BOLD, 28));
                drawCenteredString(g2, st.name.substring(0, 1), frameX + frameSize / 2, frameY + 44);
            }

            int nameX = frameX + frameSize + 18;
            g2.setFont(new Font("Georgia", Font.BOLD | Font.ITALIC, 26));
            g2.setColor(new Color(0, 0, 0, 90));
            g2.drawString(st.name, nameX + 2, 41);
            g2.setColor(st.accent.darker());
            g2.drawString(st.name, nameX, 39);
            g2.setColor(Color.WHITE);
            g2.drawString(st.name, nameX - 1, 38);

            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.setColor(st.name.equals("Princess Luna") ? Color.WHITE : st.accent.darker());
            String progress = (stageIndex < stages.length - 1)
                ? "Stage " + (stageIndex + 1) + "/9 • Next: " + stageCollected + "/" + difficulty.itemsPerStage + " • Coins: " + coins
                : "Stage 9/9 • Endless! • Coins: " + coins;
            g2.drawString(progress, nameX, 64);

            drawGlossyButton(g2, btnMenu, "Menu", st.accent.darker(), false, 18, 13);
            drawGlossyButton(g2, btnMusic, musicMuted ? "Music OFF" : "Music ON",
                musicMuted ? new Color(130, 130, 130) : st.accent, false, 18, 12);
            drawGlossyButton(g2, btnSfx, sfxMuted ? "SFX OFF" : "SFX ON",
                sfxMuted ? new Color(130, 130, 130) : st.accent.brighter(), false, 18, 12);

            g2.setFont(new Font("SansSerif", Font.BOLD, 17));
            String scoreTxt = "Score: " + score + "  Best: " + highScore;
            FontMetrics fm = g2.getFontMetrics();
            int scoreX = WIDTH - fm.stringWidth(scoreTxt) - 20;
            g2.setColor(new Color(0, 0, 0, 80));
            g2.drawString(scoreTxt, scoreX + 1, 51);
            g2.setColor(Color.WHITE);
            g2.drawString(scoreTxt, scoreX, 50);

            BufferedImage logo = loadSprite("logo");
            if (logo != null) {
                int targetH = 66;
                int targetW = (int) ((double) logo.getWidth() / logo.getHeight() * targetH);
                g2.drawImage(logo, scoreX - targetW - 14, 10, targetW, targetH, null);
            }
        }

        void drawBoard(Graphics2D g2, PonyStage st) {
            GradientPaint gp = new GradientPaint(0, 0, st.bgTop, WIDTH, ROWS * TILE, st.bgBottom);
            g2.setPaint(gp);
            g2.fillRect(0, 0, WIDTH, ROWS * TILE);

            BufferedImage bgImg = loadBgImage(st.bgFile);
            if (bgImg != null) {
                Composite old = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
                g2.drawImage(bgImg, 0, 0, WIDTH, ROWS * TILE, null);
                g2.setComposite(old);
            }

            for (Decor d : decors) {
                float alpha = 0.42f + 0.22f * (float) Math.sin(animTick + d.phase);
                g2.setColor(new Color(st.decorColor.getRed(), st.decorColor.getGreen(),
                                      st.decorColor.getBlue(), Math.min(255, (int) (alpha * 255))));
                switch (st.decorType) {
                    case "hearts": drawHeart(g2, d.x, d.y, d.size * 0.85f); break;
                    case "diamonds": drawDiamond(g2, d.x, d.y, d.size); break;
                    case "clouds":
                        g2.fillOval((int) d.x, (int) d.y, (int) (d.size * 2.1f), (int) d.size);
                        g2.fillOval((int) (d.x + d.size * 0.6), (int) (d.y - d.size * 0.4), (int) (d.size * 2.1f), (int) d.size);
                        break;
                    case "confetti": g2.fillRoundRect((int) d.x, (int) d.y, (int) d.size, (int) (d.size * 0.65), 4, 4); break;
                    case "leaves": g2.fillOval((int) d.x, (int) d.y, (int) d.size, (int) (d.size * 0.65)); break;
                    default: drawStar(g2, d.x, d.y, d.size); break;
                }
            }

            g2.setColor(new Color(255, 255, 255, st.name.equals("Princess Luna") ? 30 : 60));
            g2.setStroke(new BasicStroke(1));
            for (int r = 0; r <= ROWS; r++) g2.drawLine(0, r * TILE, WIDTH, r * TILE);
            for (int c = 0; c <= COLS; c++) g2.drawLine(c * TILE, 0, c * TILE, ROWS * TILE);
        }

        void drawHeart(Graphics2D g2, float x, float y, float s) {
            Path2D path = new Path2D.Float();
            path.moveTo(x, y + s * 0.35f);
            path.curveTo(x, y, x - s, y, x - s, y + s * 0.55f);
            path.curveTo(x - s, y + s * 1.1f, x, y + s * 1.4f, x, y + s * 1.7f);
            path.curveTo(x, y + s * 1.4f, x + s, y + s * 1.1f, x + s, y + s * 0.55f);
            path.curveTo(x + s, y, x, y, x, y + s * 0.35f);
            g2.fill(path);
        }

        void drawDiamond(Graphics2D g2, float x, float y, float s) {
            int[] xs = {(int) x, (int) (x + s), (int) x, (int) (x - s)};
            int[] ys = {(int) (y - s), (int) y, (int) (y + s), (int) y};
            g2.fillPolygon(xs, ys, 4);
        }

        void drawStar(Graphics2D g2, float x, float y, float s) {
            int[] xs = new int[8];
            int[] ys = new int[8];
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4;
                float r = (i % 2 == 0) ? s : s * 0.4f;
                xs[i] = (int) (x + Math.cos(a) * r);
                ys[i] = (int) (y + Math.sin(a) * r);
            }
            g2.fillPolygon(xs, ys, 8);
        }

        void drawCircularImage(Graphics2D g2, BufferedImage img, int x, int y, int size, Color borderColor) {
            Shape oldClip = g2.getClip();
            g2.setClip(new Ellipse2D.Float(x, y, size, size));
            g2.drawImage(img, x, y, size, size, null);
            g2.setClip(oldClip);

            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawOval(x, y, size, size);
        }

        void drawObstacles(Graphics2D g2, PonyStage st) {
            for (Obstacle o : obstacles) {
                int x = o.pos.x * TILE;
                int y = o.pos.y * TILE;

                BufferedImage img = loadObstacleSprite(o.type);
                boolean isVillain = o.type.equals("changeling") || o.type.equals("chrysalis") || o.type.equals("villain");

                if (img != null) {
                    if (isVillain) {
                        drawCircularImage(g2, img, x + 2, y + 2, TILE - 4, new Color(40, 20, 60));
                    } else {
                        g2.drawImage(img, x + 2, y + 2, TILE - 4, TILE - 4, null);
                    }
                } else if (o.type.equals("hole")) {
                    g2.setColor(new Color(15, 10, 20));
                    g2.fillOval(x + 4, y + 7, TILE - 8, TILE - 14);
                    g2.setColor(new Color(156, 39, 176));
                    g2.setStroke(new BasicStroke(2.5f));
                    g2.drawOval(x + 4, y + 7, TILE - 8, TILE - 14);
                } else {
                    g2.setColor(new Color(45, 35, 55, 220));
                    g2.fillOval(x + 3, y + 3, TILE - 6, TILE - 6);
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(2));
                    g2.drawOval(x + 3, y + 3, TILE - 6, TILE - 6);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 18));
                    drawCenteredString(g2, o.type.substring(0, 1).toUpperCase(), x + TILE / 2, y + TILE / 2 + 6);
                }
            }
        }

        void drawFood(Graphics2D g2, PonyStage st) {
            int x = food.x * TILE;
            int y = food.y * TILE;
            BufferedImage img = loadSprite(st.itemFile);
            if (img != null) {
                g2.drawImage(img, x + 2, y + 2, TILE - 4, TILE - 4, null);
            } else {
                g2.setColor(st.accent);
                g2.fillOval(x + 7, y + 7, TILE - 14, TILE - 14);
                g2.setColor(Color.WHITE);
                g2.fillOval(x + 14, y + 13, 8, 8);
            }
        }

        void drawSnake(Graphics2D g2, PonyStage st) {
            BufferedImage itemImg = loadSprite(st.itemFile);

            for (int i = snake.size() - 1; i >= 0; i--) {
                Point p = snake.get(i);
                int x = p.x * TILE;
                int y = p.y * TILE;

                if (i == 0) {
                    BufferedImage headImg = loadRawSprite(st.imageFile);
                    if (headImg != null) {
                        drawCircularImage(g2, headImg, x + 1, y + 1, TILE - 2, st.accent);
                    } else {
                        g2.setColor(st.accent);
                        g2.fillOval(x + 2, y + 2, TILE - 4, TILE - 4);
                        g2.setColor(Color.WHITE);
                        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
                        drawCenteredString(g2, st.name.substring(0, 1), x + TILE / 2, y + TILE / 2 + 7);
                    }
                } else {
                    if (itemImg != null) {
                        g2.drawImage(itemImg, x + 6, y + 6, TILE - 12, TILE - 12, null);
                    } else {
                        g2.setColor(st.trailColor);
                        int pad = Math.min(13, 6 + i / 3);
                        g2.fillOval(x + pad, y + pad, TILE - pad * 2, TILE - pad * 2);
                    }
                }
            }
        }

        void drawTransitionBanner(Graphics2D g2, PonyStage st) {
            g2.setColor(new Color(20, 10, 35, 160));
            g2.fillRect(0, 0, WIDTH, ROWS * TILE);

            int bw = 560, bh = 290;
            int bx = WIDTH / 2 - bw / 2;
            int by = ROWS * TILE / 2 - bh / 2;

            g2.setColor(Color.WHITE);
            g2.fillRoundRect(bx, by, bw, bh, 28, 28);
            g2.setColor(st.accent);
            g2.setStroke(new BasicStroke(5));
            g2.drawRoundRect(bx, by, bw, bh, 28, 28);

            g2.setFont(new Font("Georgia", Font.BOLD | Font.ITALIC, 34));
            g2.setColor(st.accent.darker());
            drawCenteredString(g2, st.name, WIDTH / 2, by + 54);

            g2.setFont(new Font("SansSerif", Font.BOLD, 20));
            g2.setColor(new Color(46, 125, 50));
            g2.drawString("Collect (" + difficulty.itemsPerStage + "):", bx + 85, by + 118);
            BufferedImage itemImg = loadSprite(st.itemFile);
            if (itemImg != null) {
                g2.drawImage(itemImg, bx + 225, by + 84, 52, 52, null);
            } else {
                g2.setColor(st.accent);
                g2.fillOval(bx + 230, by + 90, 40, 40);
            }

            g2.setColor(new Color(198, 40, 40));
            g2.drawString("Avoid:", bx + 85, by + 190);

            List<String> avoidList = new ArrayList<>(Arrays.asList(st.obstacleTypes));
            if (st.hasSuddenHoles) avoidList.add("hole");

            int ax = bx + 225;
            for (String obsType : avoidList) {
                BufferedImage obsImg = loadObstacleSprite(obsType);
                boolean isVillain = obsType.equals("changeling") || obsType.equals("chrysalis") || obsType.equals("villain");
                if (obsImg != null) {
                    if (isVillain) {
                        drawCircularImage(g2, obsImg, ax, by + 156, 50, new Color(40, 20, 60));
                    } else {
                        g2.drawImage(obsImg, ax, by + 156, 50, 50, null);
                    }
                } else if (obsType.equals("hole")) {
                    g2.setColor(new Color(15, 10, 20));
                    g2.fillOval(ax + 4, by + 162, 42, 36);
                    g2.setColor(new Color(156, 39, 176));
                    g2.setStroke(new BasicStroke(2.5f));
                    g2.drawOval(ax + 4, by + 162, 42, 36);
                } else {
                    g2.setColor(new Color(45, 35, 55));
                    g2.fillOval(ax + 3, by + 159, 44, 44);
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 18));
                    drawCenteredString(g2, obsType.substring(0, 1).toUpperCase(), ax + 25, by + 188);
                }
                ax += 68;
            }

            g2.setFont(new Font("SansSerif", Font.BOLD, 16));
            g2.setColor(st.accent.darker());
            drawCenteredString(g2, "Click anywhere or press SPACE / ENTER to start!", WIDTH / 2, by + bh - 26);
        }

        void drawOverlay(Graphics2D g2, String title, String subtitle, Color bg) {
            g2.setColor(bg);
            g2.fillRect(0, 0, WIDTH, ROWS * TILE);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Georgia", Font.BOLD, 44));
            drawCenteredString(g2, title, WIDTH / 2, ROWS * TILE / 2 - 10);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
            drawCenteredString(g2, subtitle, WIDTH / 2, ROWS * TILE / 2 + 30);
        }

        void drawCenteredString(Graphics2D g2, String text, int cx, int y) {
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, cx - fm.stringWidth(text) / 2, y);
        }

        static BufferedImage removeOuterBackground(BufferedImage src, int tolerance) {
            int w = src.getWidth();
            int h = src.getHeight();
            BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = out.createGraphics();
            g2.drawImage(src, 0, 0, null);
            g2.dispose();

            int corner = out.getRGB(0, 0);
            int bgR = (corner >>> 16) & 0xFF;
            int bgG = (corner >>> 8) & 0xFF;
            int bgB = corner & 0xFF;

            boolean[][] visited = new boolean[h][w];
            ArrayDeque<int[]> queue = new ArrayDeque<>();

            for (int x = 0; x < w; x++) {
                queue.add(new int[]{x, 0});
                queue.add(new int[]{x, h - 1});
            }
            for (int y = 0; y < h; y++) {
                queue.add(new int[]{0, y});
                queue.add(new int[]{w - 1, y});
            }

            int[] dxs = {1, -1, 0, 0};
            int[] dys = {0, 0, 1, -1};

            while (!queue.isEmpty()) {
                int[] cur = queue.poll();
                int x = cur[0], y = cur[1];
                if (x < 0 || x >= w || y < 0 || y >= h || visited[y][x]) continue;
                visited[y][x] = true;

                int argb = out.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                int r = (argb >>> 16) & 0xFF;
                int g = (argb >>> 8) & 0xFF;
                int b = argb & 0xFF;

                int diff = Math.abs(r - bgR) + Math.abs(g - bgG) + Math.abs(b - bgB);
                if (a < 20 || diff <= tolerance) {
                    out.setRGB(x, y, 0x00000000);
                    for (int i = 0; i < 4; i++) {
                        queue.add(new int[]{x + dxs[i], y + dys[i]});
                    }
                }
            }
            return out;
        }

        File findImageFile(String baseName) {
            String[] exts = {".png", ".jpg", ".jpeg", ".png.jpg", ".png.jpeg", ".jpg.png", ".png.png"};
            for (String dir : SEARCH_DIRS) {
                for (String ext : exts) {
                    File f = new File(dir + baseName + ext);
                    if (f.exists()) return f;
                }
            }
            return null;
        }

        BufferedImage loadObstacleSprite(String baseName) {
            String key = "obs_" + baseName;
            if (spriteCache.containsKey(key)) return spriteCache.get(key);

            File f = findImageFile(baseName);
            if (f == null && baseName.equals("villain")) {
                String[] alts = {"villains", "discord", "sombra", "tirek", "nightmare", "enemy"};
                for (String alt : alts) {
                    f = findImageFile(alt);
                    if (f != null) break;
                }
            }
            if (f == null) {
                spriteCache.put(key, null);
                return null;
            }
            try {
                BufferedImage raw = ImageIO.read(f);
                int tol = (baseName.equals("hole") || baseName.equals("black_moon") || baseName.equals("dark_magic")) ? 95 : 70;
                BufferedImage clean = removeOuterBackground(raw, tol);
                spriteCache.put(key, clean);
                return clean;
            } catch (IOException ex) {
                spriteCache.put(key, null);
                return null;
            }
        }

        BufferedImage loadRawSprite(String baseName) {
            if (rawCache.containsKey(baseName)) return rawCache.get(baseName);
            File f = findImageFile(baseName);
            if (f == null) {
                rawCache.put(baseName, null);
                return null;
            }
            try {
                BufferedImage img = ImageIO.read(f);
                rawCache.put(baseName, img);
                return img;
            } catch (IOException ex) {
                rawCache.put(baseName, null);
                return null;
            }
        }

        BufferedImage loadSprite(String baseName) {
            if (spriteCache.containsKey(baseName)) return spriteCache.get(baseName);
            File f = findImageFile(baseName);
            if (f == null) {
                spriteCache.put(baseName, null);
                return null;
            }
            try {
                BufferedImage raw = ImageIO.read(f);
                BufferedImage clean = removeOuterBackground(raw, 55);
                spriteCache.put(baseName, clean);
                return clean;
            } catch (IOException ex) {
                spriteCache.put(baseName, null);
                return null;
            }
        }

        BufferedImage loadBgImage(String baseName) {
            if (bgCache.containsKey(baseName)) return bgCache.get(baseName);
            File f = findImageFile(baseName);
            if (f == null) {
                bgCache.put(baseName, null);
                return null;
            }
            try {
                BufferedImage img = ImageIO.read(f);
                bgCache.put(baseName, img);
                return img;
            } catch (IOException ex) {
                bgCache.put(baseName, null);
                return null;
            }
        }

        File findAudioFile(String[] keywords) {
            for (String dir : SEARCH_DIRS) {
                File folder = dir.isEmpty() ? new File(".") : new File(dir);
                File[] files = folder.listFiles();
                if (files == null) continue;
                for (String key : keywords) {
                    String kl = key.toLowerCase();
                    for (File f : files) {
                        if (!f.isFile()) continue;
                        String nl = f.getName().toLowerCase();
                        if (nl.endsWith(".wav") && (nl.equals(kl + ".wav") || nl.contains(kl))) {
                            return f;
                        }
                    }
                }
            }
            return null;
        }

        AudioInputStream openDecodedAudio(File f) throws Exception {
            AudioInputStream audio = AudioSystem.getAudioInputStream(f);
            AudioFormat baseFormat = audio.getFormat();
            AudioFormat decodedFormat = new AudioFormat(
                AudioFormat.Encoding.PCM_SIGNED,
                baseFormat.getSampleRate(),
                16,
                baseFormat.getChannels(),
                baseFormat.getChannels() * 2,
                baseFormat.getSampleRate(),
                false
            );
            return AudioSystem.getAudioInputStream(decodedFormat, audio);
        }

        void startBgm() {
            String[] pianoKeys = {
                "My Little Pony Friendship Is Magic (Theme Song) EASY Piano Tutorial",
                "Theme Song",
                "My Little Pony",
                "bgm_menu",
                "bgm_game",
                "piano"
            };
            File f = findAudioFile(pianoKeys);
            if (f == null) {
                System.out.println("BGM NOT FOUND");
                return;
            }
            try {
                AudioInputStream decodedAudio = openDecodedAudio(f);
                bgmClip = AudioSystem.getClip();
                bgmClip.open(decodedAudio);
                setClipVolume(bgmClip, -4.0f);
                if (!musicMuted) {
                    bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
                    bgmClip.start();
                }
            } catch (Exception ex) {
                System.out.println("BGM ERROR (" + f.getName() + "): " + ex.getMessage());
            }
        }

        void setClipVolume(Clip clip, float gainDb) {
            try {
                FloatControl vol = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                float clamped = Math.max(vol.getMinimum(), Math.min(vol.getMaximum(), gainDb));
                vol.setValue(clamped);
            } catch (Exception ignored) {
            }
        }

        void playClickSound() {
            playAnySound(new String[]{"mixkit-select-click-1109 (1)", "mixkit-select-click", "click"});
        }

        void playAnySound(String[] keywords) {
            if (sfxMuted) return;
            File f = findAudioFile(keywords);
            if (f == null) {
                System.out.println("Sound NOT FOUND for: " + Arrays.toString(keywords));
                return;
            }
            try {
                AudioInputStream decodedAudio = openDecodedAudio(f);
                Clip clip = AudioSystem.getClip();
                clip.open(decodedAudio);
                setClipVolume(clip, 0.0f);
                clip.start();
            } catch (Exception ex) {
                System.out.println("Sound ERROR (" + f.getName() + "): " + ex.getMessage());
            }
        }

        int loadHighScore() {
            for (String dir : SEARCH_DIRS) {
                File f = new File(dir + HIGH_SCORE_FILE);
                if (f.exists()) {
                    try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                        return Integer.parseInt(br.readLine().trim());
                    } catch (Exception ignored) {
                    }
                }
            }
            return 0;
        }

        void saveHighScore(int val) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(HIGH_SCORE_FILE))) {
                pw.println(val);
            } catch (IOException ignored) {
            }
        }

        void loadHistory() {
            scoreHistory.clear();
            File f = new File(HISTORY_FILE);
            if (!f.exists()) return;
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                String line;
                while ((line = br.readLine()) != null && scoreHistory.size() < 10) {
                    scoreHistory.add(Integer.parseInt(line.trim()));
                }
            } catch (Exception ignored) {
            }
        }

        void addScoreToHistory(int newScore) {
            scoreHistory.add(0, newScore);
            while (scoreHistory.size() > 10) scoreHistory.remove(scoreHistory.size() - 1);
            try (PrintWriter pw = new PrintWriter(new FileWriter(HISTORY_FILE))) {
                for (int s : scoreHistory) pw.println(s);
            } catch (IOException ignored) {
            }
        }

        @Override
        public void keyPressed(KeyEvent e) {
            int k = e.getKeyCode();
            if (state == State.TRANSITION) {
                if (k == KeyEvent.VK_SPACE || k == KeyEvent.VK_ENTER) {
                    playClickSound();
                    startPlayingFromTransition();
                } else if (k == KeyEvent.VK_ESCAPE) {
                    goToMenu();
                }
                return;
            }
            if ((k == KeyEvent.VK_UP || k == KeyEvent.VK_W) && dy != 1) { nextDx = 0; nextDy = -1; }
            else if ((k == KeyEvent.VK_DOWN || k == KeyEvent.VK_S) && dy != -1) { nextDx = 0; nextDy = 1; }
            else if ((k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) && dx != 1) { nextDx = -1; nextDy = 0; }
            else if ((k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) && dx != -1) { nextDx = 1; nextDy = 0; }
            else if (k == KeyEvent.VK_SPACE || k == KeyEvent.VK_P) {
                if (state == State.PLAYING) { state = State.PAUSED; gameTimer.stop(); repaint(); }
                else if (state == State.PAUSED) { state = State.PLAYING; gameTimer.start(); repaint(); }
            } else if (k == KeyEvent.VK_M) {
                toggleMusicMute();
            } else if (k == KeyEvent.VK_S && state != State.PLAYING) {
                toggleSfxMute();
            } else if (k == KeyEvent.VK_ESCAPE && state != State.MENU) {
                goToMenu();
            } else if (k == KeyEvent.VK_R && (state == State.PLAYING || state == State.PAUSED || state == State.GAME_OVER)) {
                startGame();
            }
        }

        @Override public void keyReleased(KeyEvent e) {}
        @Override public void keyTyped(KeyEvent e) {}
    }
}