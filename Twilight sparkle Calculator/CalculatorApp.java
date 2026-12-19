import javax.imageio.ImageIO;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.GeneralPath;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.LinkedList;
import java.util.Queue;

public class CalculatorApp extends JFrame implements ActionListener {

    private static final Color TWILIGHT_SKIN   = new Color(216, 188, 232);
    private static final Color PANEL_SOFT_BG   = new Color(228, 204, 240);
    private static final Color HAIR_PINK       = new Color(237, 69, 145);
    private static final Color HAIR_PURPLE     = new Color(75, 31, 111);
    private static final Color DISPLAY_BG      = new Color(248, 243, 251);
    private static final Color MEMORY_BG       = new Color(248, 200, 224);
    private static final Color HISTORY_BG      = new Color(252, 245, 255);

    private JTextField display;
    private JLabel memoryLabel;
    private JTextArea historyArea;

    private double firstNumber = 0;
    private String operator = "";
    private boolean startNewNumber = true;
    private double memoryValue = 0;

    public CalculatorApp() {
        setTitle("Twilight Sparkle Magic Calculator *");
        setSize(760, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(12, 10));
        mainPanel.setBackground(TWILIGHT_SKIN);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HAIR_PURPLE, 3),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(TWILIGHT_SKIN);

        JPanel headerImagesRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 0));
        headerImagesRow.setBackground(PANEL_SOFT_BG);
        headerImagesRow.setBorder(BorderFactory.createLineBorder(HAIR_PINK, 2, true));

        JLabel humanSticker = createCleanImageLabel("twilight_human.jpg", 340, 210, 42, false);
        JLabel logoSticker  = createCleanImageLabel("mlp_logo.jpg", 220, 175, 45, false);

        headerImagesRow.add(humanSticker);
        headerImagesRow.add(logoSticker);

        topPanel.add(headerImagesRow);
        topPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        JPanel displayRow = new JPanel(new BorderLayout(12, 0));
        displayRow.setBackground(TWILIGHT_SKIN);

        display = new JTextField("0");
        display.setFont(new Font("Georgia", Font.BOLD, 28));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setBackground(DISPLAY_BG);
        display.setForeground(HAIR_PURPLE);
        display.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HAIR_PURPLE, 2, true),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
        displayRow.add(display, BorderLayout.CENTER);

        JLabel cutieMarkLabel = createCleanImageLabel("cutiemark.jpg", 68, 68, 45, false);
        displayRow.add(cutieMarkLabel, BorderLayout.EAST);

        topPanel.add(displayRow);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(14, 10));
        centerPanel.setBackground(TWILIGHT_SKIN);

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(TWILIGHT_SKIN);
        leftPanel.setPreferredSize(new Dimension(265, 0));

        JPanel memoryBox = new JPanel(new BorderLayout());
        memoryBox.setBackground(MEMORY_BG);
        memoryBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HAIR_PINK, 2, true),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        memoryBox.setMaximumSize(new Dimension(265, 52));
        memoryBox.setPreferredSize(new Dimension(265, 52));

        JLabel mTitle = new JLabel("M *", SwingConstants.LEFT);
        mTitle.setFont(new Font("Georgia", Font.BOLD, 12));
        mTitle.setForeground(HAIR_PURPLE);
        memoryBox.add(mTitle, BorderLayout.NORTH);

        memoryLabel = new JLabel("0.00", SwingConstants.RIGHT);
        memoryLabel.setFont(new Font("Georgia", Font.BOLD, 18));
        memoryLabel.setForeground(HAIR_PURPLE);
        memoryBox.add(memoryLabel, BorderLayout.CENTER);

        leftPanel.add(memoryBox);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 6)));

        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Georgia", Font.PLAIN, 12));
        historyArea.setBackground(HISTORY_BG);
        historyArea.setForeground(HAIR_PURPLE);
        historyArea.setMargin(new Insets(4, 8, 4, 8));
        historyArea.append("* Ready for magic!\n");

        JScrollPane historyScroll = new JScrollPane(historyArea);
        historyScroll.setPreferredSize(new Dimension(265, 95));
        historyScroll.setMaximumSize(new Dimension(265, 95));

        Border histBorder = BorderFactory.createLineBorder(HAIR_PURPLE, 2, true);
        TitledBorder titledHist = BorderFactory.createTitledBorder(histBorder, " History ");
        titledHist.setTitleFont(new Font("Georgia", Font.BOLD, 12));
        titledHist.setTitleColor(HAIR_PURPLE);
        historyScroll.setBorder(titledHist);

        leftPanel.add(historyScroll);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 4)));

        JLabel ponySticker = createCleanImageLabel("twilight_pony_new.jpg", 255, 265, 22, true);
        ponySticker.setAlignmentX(Component.CENTER_ALIGNMENT);
        leftPanel.add(ponySticker);

        centerPanel.add(leftPanel, BorderLayout.WEST);

        JPanel buttonsWrapper = new JPanel(new BorderLayout());
        buttonsWrapper.setBackground(PANEL_SOFT_BG);
        buttonsWrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HAIR_PURPLE, 2, true),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)
        ));

        JPanel buttonsPanel = new JPanel(new GridLayout(5, 4, 4, 4));
        buttonsPanel.setBackground(PANEL_SOFT_BG);

        String[] buttons = {
            "7", "8", "9", "÷",
            "4", "5", "6", "×",
            "1", "2", "3", "-",
            "0", ".", "=", "+",
            "C", "M+", "M-", "MC"
        };

        for (String text : buttons) {
            HeartButton btn = new HeartButton(text);
            btn.addActionListener(this);
            buttonsPanel.add(btn);
        }

        buttonsWrapper.add(buttonsPanel, BorderLayout.CENTER);
        centerPanel.add(buttonsWrapper, BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);

        playSound("hello-are-you-ready-for-magic-_1_.wav");
    }

    private void playSound(String fileName) {
        try {
            File soundFile = new File(fileName);
            if (!soundFile.exists()) {
                return;
            }
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.start();
        } catch (Exception ex) {
        }
    }

    private JLabel createCleanImageLabel(String fileName, int maxWidth, int maxHeight, int tolerance, boolean cropBottomLine) {
        try {
            File file = new File(fileName);
            if (!file.exists()) {
                return createPlaceholder(fileName, maxWidth, maxHeight);
            }

            BufferedImage original = ImageIO.read(file);
            if (original == null) {
                return createPlaceholder(fileName, maxWidth, maxHeight);
            }

            if (cropBottomLine && original.getHeight() > 20) {
                int newHeight = (int) (original.getHeight() * 0.94);
                original = original.getSubimage(0, 0, original.getWidth(), newHeight);
            }

            BufferedImage transparentImg = removeBackgroundFromEdges(original, tolerance);

            double scaleX = (double) maxWidth / transparentImg.getWidth();
            double scaleY = (double) maxHeight / transparentImg.getHeight();
            double scale = Math.min(scaleX, scaleY);
            int newW = Math.max(1, (int) (transparentImg.getWidth() * scale));
            int newH = Math.max(1, (int) (transparentImg.getHeight() * scale));

            Image scaled = transparentImg.getScaledInstance(newW, newH, Image.SCALE_SMOOTH);
            return new JLabel(new ImageIcon(scaled));

        } catch (Exception ex) {
            return createPlaceholder(fileName, maxWidth, maxHeight);
        }
    }

    private BufferedImage removeBackgroundFromEdges(BufferedImage image, int tolerance) {
        int w = image.getWidth();
        int h = image.getHeight();
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                result.setRGB(x, y, (0xFF << 24) | (image.getRGB(x, y) & 0xFFFFFF));
            }
        }

        int bgColor = image.getRGB(0, 0);
        int bgR = (bgColor >> 16) & 0xFF;
        int bgG = (bgColor >> 8) & 0xFF;
        int bgB = bgColor & 0xFF;

        boolean[][] visited = new boolean[w][h];
        Queue<Point> queue = new LinkedList<>();

        for (int x = 0; x < w; x++) {
            queue.add(new Point(x, 0));
            queue.add(new Point(x, h - 1));
        }
        for (int y = 0; y < h; y++) {
            queue.add(new Point(0, y));
            queue.add(new Point(w - 1, y));
        }

        while (!queue.isEmpty()) {
            Point p = queue.poll();
            int x = p.x;
            int y = p.y;

            if (x < 0 || x >= w || y < 0 || y >= h || visited[x][y]) {
                continue;
            }
            visited[x][y] = true;

            int pixel = image.getRGB(x, y);
            int r = (pixel >> 16) & 0xFF;
            int g = (pixel >> 8) & 0xFF;
            int b = pixel & 0xFF;

            if (Math.abs(r - bgR) <= tolerance &&
                Math.abs(g - bgG) <= tolerance &&
                Math.abs(b - bgB) <= tolerance) {

                result.setRGB(x, y, 0x00000000);

                queue.add(new Point(x + 1, y));
                queue.add(new Point(x - 1, y));
                queue.add(new Point(x, y + 1));
                queue.add(new Point(x, y - 1));
            }
        }
        return result;
    }

    private JLabel createPlaceholder(String fileName, int width, int height) {
        JLabel placeholder = new JLabel(fileName, SwingConstants.CENTER);
        placeholder.setPreferredSize(new Dimension(width, height));
        placeholder.setFont(new Font("Arial", Font.PLAIN, 10));
        placeholder.setForeground(HAIR_PURPLE);
        placeholder.setBorder(BorderFactory.createDashedBorder(HAIR_PINK));
        return placeholder;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if (cmd.matches("[0-9]")) {
            if (startNewNumber || display.getText().equals("0") || display.getText().contains("magic")) {
                display.setText(cmd);
                startNewNumber = false;
            } else {
                display.setText(display.getText() + cmd);
            }
        } else if (cmd.equals(".")) {
            if (startNewNumber || display.getText().contains("magic")) {
                display.setText("0.");
                startNewNumber = false;
            } else if (!display.getText().contains(".")) {
                display.setText(display.getText() + ".");
            }
        } else if (cmd.equals("C")) {
            display.setText("0");
            firstNumber = 0;
            operator = "";
            startNewNumber = true;
            addHistory("* Magic cleared!");
        } else if (cmd.equals("M+")) {
            double val = parseDisplay();
            memoryValue += val;
            updateMemoryLabel();
            addHistory("* Stored +" + formatNum(val) + " in M");
            startNewNumber = true;
        } else if (cmd.equals("M-")) {
            double val = parseDisplay();
            memoryValue -= val;
            updateMemoryLabel();
            addHistory("* Subtracted " + formatNum(val) + " from M");
            startNewNumber = true;
        } else if (cmd.equals("MC")) {
            memoryValue = 0;
            updateMemoryLabel();
            addHistory("* Memory reset!");
        } else if (cmd.equals("=")) {
            if (!operator.isEmpty()) {
                calculate(parseDisplay());
                operator = "";
            }
            startNewNumber = true;
        } else {
            firstNumber = parseDisplay();
            operator = cmd;
            startNewNumber = true;
        }
    }

    private void calculate(double secondNumber) {
        double result = secondNumber;
        switch (operator) {
            case "+": result = firstNumber + secondNumber; break;
            case "-": result = firstNumber - secondNumber; break;
            case "×": result = firstNumber * secondNumber; break;
            case "÷":
                if (secondNumber == 0) {
                    display.setText("This magic is error! *");
                    addHistory(formatNum(firstNumber) + " ÷ 0 = Magic Error *");
                    playSound("oh-no-this-magic-is-impossible.wav");
                    return;
                }
                result = firstNumber / secondNumber;
                break;
        }
        String resStr = formatNum(result);
        display.setText(resStr);
        addHistory(formatNum(firstNumber) + " " + operator + " " + formatNum(secondNumber) + " = " + resStr);
    }

    private void addHistory(String line) {
        historyArea.append(line + "\n");
        historyArea.setCaretPosition(historyArea.getDocument().getLength());
    }

    private String formatNum(double num) {
        if (num == (long) num) {
            return String.valueOf((long) num);
        }
        return String.format("%.2f", num);
    }

    private double parseDisplay() {
        try {
            return Double.parseDouble(display.getText());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private void updateMemoryLabel() {
        memoryLabel.setText(String.format("%.2f", memoryValue));
    }

    static class HeartButton extends JButton {
        public HeartButton(String text) {
            super(text);
            setFont(new Font("Book Antiqua", Font.BOLD | Font.ITALIC, 25));
            setForeground(new Color(55, 10, 88));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        private GeneralPath createHeartPath(double ox, double oy, double size) {
            GeneralPath heart = new GeneralPath();
            heart.moveTo(ox + size / 2.0, oy + size * 0.93);
            heart.curveTo(ox + size * 0.02, oy + size * 0.62, ox + size * 0.00, oy + size * 0.12, ox + size * 0.29, oy + size * 0.06);
            heart.curveTo(ox + size * 0.45, oy + size * 0.04, ox + size * 0.50, oy + size * 0.22, ox + size * 0.50, oy + size * 0.26);
            heart.curveTo(ox + size * 0.50, oy + size * 0.22, ox + size * 0.55, oy + size * 0.04, ox + size * 0.71, oy + size * 0.06);
            heart.curveTo(ox + size * 1.00, oy + size * 0.12, ox + size * 0.98, oy + size * 0.62, ox + size / 2.0, oy + size * 0.93);
            heart.closePath();
            return heart;
        }

        private void drawMiniStar(Graphics2D g2, double cx, double cy, double r, Color color) {
            GeneralPath star = new GeneralPath();
            star.moveTo(cx, cy - r);
            star.lineTo(cx + r * 0.28, cy - r * 0.28);
            star.lineTo(cx + r, cy);
            star.lineTo(cx + r * 0.28, cy + r * 0.28);
            star.lineTo(cx, cy + r);
            star.lineTo(cx - r * 0.28, cy + r * 0.28);
            star.lineTo(cx - r, cy);
            star.lineTo(cx - r * 0.28, cy - r * 0.28);
            star.closePath();
            g2.setColor(color);
            g2.fill(star);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int size = Math.min(w, h) + 4;
            double ox = (w - size) / 2.0;
            double oy = (h - size) / 2.0;
            double pressOffset = getModel().isPressed() ? 2.0 : 0.0;

            if (!getModel().isPressed()) {
                GeneralPath shadowHeart = createHeartPath(ox + 2, oy + 4, size);
                g2.setColor(new Color(75, 31, 111, 75));
                g2.fill(shadowHeart);
            }

            GeneralPath heart = createHeartPath(ox, oy + pressOffset, size);
            Color topColor, bottomColor;
            if (getModel().isPressed()) {
                topColor = new Color(210, 45, 120);
                bottomColor = new Color(155, 25, 90);
            } else if (getModel().isRollover()) {
                topColor = new Color(255, 145, 200);
                bottomColor = new Color(235, 65, 145);
            } else {
                topColor = new Color(255, 120, 185);
                bottomColor = new Color(218, 42, 122);
            }
            GradientPaint gradient = new GradientPaint(
                    (float) ox, (float) (oy + pressOffset), topColor,
                    (float) ox, (float) (oy + size + pressOffset), bottomColor
            );
            g2.setPaint(gradient);
            g2.fill(heart);

            GeneralPath innerHeart = createHeartPath(ox + size * 0.06, oy + size * 0.06 + pressOffset, size * 0.88);
            g2.setColor(new Color(255, 235, 248, 170));
            g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(innerHeart);

            g2.setColor(new Color(255, 255, 255, 120));
            g2.fillOval((int) (ox + size * 0.16), (int) (oy + size * 0.17 + pressOffset),
                        (int) (size * 0.22), (int) (size * 0.14));

            g2.setColor(HAIR_PURPLE);
            g2.setStroke(new BasicStroke(2.2f));
            g2.draw(heart);

            drawMiniStar(g2, ox + size * 0.78, oy + size * 0.23 + pressOffset, size * 0.09, new Color(255, 245, 190));
            drawMiniStar(g2, ox + size * 0.22, oy + size * 0.63 + pressOffset, size * 0.06, new Color(255, 255, 255, 230));

            String text = getText();
            Font baseFont = text.length() > 1
                    ? new Font("Book Antiqua", Font.BOLD | Font.ITALIC, 18)
                    : new Font("Book Antiqua", Font.BOLD | Font.ITALIC, 26);
            g2.setFont(baseFont);

            FontMetrics fm = g2.getFontMetrics();
            int textX = (w - fm.stringWidth(text)) / 2;
            int textY = (h - fm.getHeight()) / 2 + fm.getAscent() - 2 + (int) pressOffset;

            g2.setColor(new Color(255, 248, 255, 245));
            g2.drawString(text, textX + 1, textY + 1);
            g2.drawString(text, textX - 1, textY - 1);
            g2.drawString(text, textX + 1, textY - 1);
            g2.drawString(text, textX - 1, textY + 1);

            g2.setColor(getForeground());
            g2.drawString(text, textX, textY);

            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CalculatorApp::new);
    }
}