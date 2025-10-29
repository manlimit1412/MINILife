import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class FarmGame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;

    public FarmGame() {
        setTitle("Farm Game");
        setSize(2000, 1200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        JPanel menuPanel = createMenuPanel();

        JPanel selectPanel = createCharacterSelectPanel();

        mainPanel.add(menuPanel, "menu");
        mainPanel.add(selectPanel, "select");

        setContentPane(mainPanel);
        cardLayout.show(mainPanel, "menu");

        setVisible(true);
    }

    private JPanel createMenuPanel() {
        JPanel panel = new JPanel() {
            private Image bg = new ImageIcon("res/pk.jpg").getImage();
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
            }
        };
        panel.setLayout(new GridBagLayout());

        JButton startBtn = new JButton("Start");
        JButton exitBtn = new JButton("Exit");

        Font f = new Font("TH Sarabun New", Font.BOLD, 60);
        startBtn.setFont(f);
        exitBtn.setFont(f);
        startBtn.setFocusPainted(false);
        exitBtn.setFocusPainted(false);
        startBtn.setBackground(new Color(0, 180, 0));
        exitBtn.setBackground(new Color(200, 0, 0));
        startBtn.setForeground(Color.WHITE);
        exitBtn.setForeground(Color.WHITE);

        startBtn.setPreferredSize(new Dimension(300, 100));
        exitBtn.setPreferredSize(new Dimension(300, 100));

        startBtn.addActionListener(e -> cardLayout.show(mainPanel, "select"));
        exitBtn.addActionListener(e -> System.exit(0));

        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 0, 40));
        buttonPanel.setOpaque(false);
        buttonPanel.add(startBtn);
        buttonPanel.add(exitBtn);

        panel.add(buttonPanel);
        return panel;
    }

    private JPanel createCharacterSelectPanel() {
        JPanel selectPanel = new JPanel(new GridLayout(1, 2, 100, 100));
        selectPanel.setBackground(new Color(150, 200, 255));

        ImageIcon femaleIcon = new ImageIcon(new ImageIcon("res/P11.png").getImage().getScaledInstance(400, 400, Image.SCALE_SMOOTH));
        ImageIcon maleIcon = new ImageIcon(new ImageIcon("res/P21.png").getImage().getScaledInstance(400, 400, Image.SCALE_SMOOTH));

        JButton femaleBtn = new JButton(femaleIcon);
        JButton maleBtn = new JButton(maleIcon);

        femaleBtn.setBackground(Color.WHITE);
        maleBtn.setBackground(Color.WHITE);
        femaleBtn.setFocusPainted(false);
        maleBtn.setFocusPainted(false);

        femaleBtn.addActionListener(e -> startGame("female"));
        maleBtn.addActionListener(e -> startGame("male"));

        selectPanel.add(femaleBtn);
        selectPanel.add(maleBtn);
        return selectPanel;
    }

    private void startGame(String selectedCharacter) {
        GamePanel game = new GamePanel(selectedCharacter);
        setContentPane(game);
        revalidate();
        game.requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FarmGame::new);
    }
}

class GamePanel extends JPanel implements KeyListener {
    private Image[] characterImages;
    private int currentCharacterIndex = 0;
    private int characterWidth = 100, characterHeight = 100;
    private int x = 100, y = 100;
    private boolean upPressed, downPressed, leftPressed, rightPressed;

    private Image[][] mapBackgrounds;
    private int currentMapIndex = 0;
    private int currentSeasonIndex = 0;
    private boolean isFadingMap = false, isFadingSeason = false;
    private int fadeAlpha = 0;
    private boolean mapChangedOnce = false;
    private boolean gameEnded = false;

    private class Plot {
        int x, y;
        Image image;
        String cropType = null;
        long plantedTime = 0;
        int growth = 0;
        Plot(int x, int y, Image image) { this.x=x; this.y=y; this.image=image; }
    }

    private ArrayList<Plot> plots = new ArrayList<>();
    private Image plotEmpty;
    private Random random = new Random();

    private Image riceSeedImg, riceYoungImg, riceFullImg;
    private Image berrySeedImg, berryYoungImg, berryFullImg;
    private Image cabbageSeedImg, cabbageYoungImg, cabbageFullImg;

    private int money = 0;
    private int riceSeeds = 2, berrySeeds = 2, cabbageSeeds = 2;

    public GamePanel(String selectedCharacter) {
        setFocusable(true);
        addKeyListener(this);

        mapBackgrounds = new Image[2][2];
        mapBackgrounds[0][0] = new ImageIcon("res/M11.jpg").getImage();
        mapBackgrounds[0][1] = new ImageIcon("res/M12.jpg").getImage();
        mapBackgrounds[1][0] = new ImageIcon("res/M21.jpg").getImage();
        mapBackgrounds[1][1] = new ImageIcon("res/M22.jpg").getImage();

        if (selectedCharacter.equals("male")) {
            characterImages = new Image[]{
                new ImageIcon("res/P21.png").getImage().getScaledInstance(characterWidth, characterHeight, Image.SCALE_SMOOTH),
                new ImageIcon("res/P22.png").getImage().getScaledInstance(characterWidth, characterHeight, Image.SCALE_SMOOTH)
            };
        } else {
            characterImages = new Image[]{
                new ImageIcon("res/P11.png").getImage().getScaledInstance(characterWidth, characterHeight, Image.SCALE_SMOOTH),
                new ImageIcon("res/P12.png").getImage().getScaledInstance(characterWidth, characterHeight, Image.SCALE_SMOOTH)
            };
        }

        plotEmpty = new ImageIcon("res/A.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);
        riceSeedImg = new ImageIcon("res/R1.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);
        riceYoungImg = new ImageIcon("res/R2.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);
        riceFullImg = new ImageIcon("res/R3.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);
        berrySeedImg = new ImageIcon("res/V1.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);
        berryYoungImg = new ImageIcon("res/V2.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);
        berryFullImg = new ImageIcon("res/V3.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);
        cabbageSeedImg = new ImageIcon("res/K1.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);
        cabbageYoungImg = new ImageIcon("res/K2.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);
        cabbageFullImg = new ImageIcon("res/K3.png").getImage().getScaledInstance(60,60,Image.SCALE_SMOOTH);

        setupPlots();

        new Timer(200, e -> { currentCharacterIndex = (currentCharacterIndex + 1) % characterImages.length; repaint(); }).start();
        new Timer(60000, e -> changeSeason()).start();

        new Timer(50, e -> {
            if (!gameEnded) {
                int speed = 3;
                if (upPressed) y -= speed;
                if (downPressed) y += speed;
                if (leftPressed) x -= speed;
                if (rightPressed) x += speed;

                x = Math.max(0, Math.min(x, getWidth() - characterWidth));
                y = Math.max(0, Math.min(y, getHeight() - characterHeight));

                updateCrops();
                checkMapChange();
            }
            repaint();
        }).start();
    }

    private void setupPlots() {
        plots.clear();
        int startX = 600, startY = 350;
        int spacingX = 90, spacingY = 75;

        if (currentMapIndex == 0) {
            for (int row = 0; row < 3; row++)
                for (int col = 0; col < 4; col++)
                    plots.add(new Plot(startX + col * spacingX, startY + row * spacingY, plotEmpty));
        } else {
            int[] cols = {4, 3, 2, 1};
            int shiftRight = 250;
            for (int row = 0; row < cols.length; row++) {
                int numCols = cols[row];
                int offsetX = (4 - numCols) * spacingX / 2;
                for (int col = 0; col < numCols; col++)
                    plots.add(new Plot(startX + offsetX + col * spacingX + shiftRight, startY + row * spacingY, plotEmpty));
            }
        }
    }

    private void changeSeason() {
        if (isFadingSeason) return;
        isFadingSeason = true;
        fadeAlpha = 0;

        Timer fadeTimer = new Timer(50, null);
        fadeTimer.addActionListener(e -> {
            fadeAlpha += 15;
            if (fadeAlpha >= 125 && fadeAlpha < 140) {
                currentSeasonIndex = 1 - currentSeasonIndex;
            }
            if (fadeAlpha >= 255) {
                fadeAlpha = 255;
                ((Timer)e.getSource()).stop();
                Timer fadeOut = new Timer(50, ev -> {
                    fadeAlpha -= 15;
                    if (fadeAlpha <= 0) {
                        fadeAlpha = 0;
                        isFadingSeason = false;
                        ((Timer)ev.getSource()).stop();
                    }
                    repaint();
                });
                fadeOut.start();
            }
            repaint();
        });
        fadeTimer.start();
    }

    private void updateCrops() {
        long now = System.currentTimeMillis();
        for (Plot p : plots) {
            if (p.cropType != null) {
                int growTime = switch (p.cropType) {
                    case "rice" -> 10000;
                    case "cabbage" -> 20000;
                    case "berry" -> 30000;
                    default -> 0;
                };
                long elapsed = now - p.plantedTime;
                p.growth = (int) Math.min(100, (elapsed * 100.0 / growTime));

                if (p.growth <= 40)
                    p.image = switch (p.cropType) {
                        case "rice" -> riceSeedImg;
                        case "berry" -> berrySeedImg;
                        case "cabbage" -> cabbageSeedImg;
                        default -> plotEmpty;
                    };
                else if (p.growth < 100)
                    p.image = switch (p.cropType) {
                        case "rice" -> riceYoungImg;
                        case "berry" -> berryYoungImg;
                        case "cabbage" -> cabbageYoungImg;
                        default -> plotEmpty;
                    };
                else
                    p.image = switch (p.cropType) {
                        case "rice" -> riceFullImg;
                        case "berry" -> berryFullImg;
                        case "cabbage" -> cabbageFullImg;
                        default -> plotEmpty;
                    };
            }
        }
    }

    private void checkMapChange() {
        if (money >= 500 && !isFadingMap && !mapChangedOnce && !gameEnded) {
            mapChangedOnce = true;
            isFadingMap = true;
            fadeAlpha = 0;

            Timer fadeIn = new Timer(50, null);
            fadeIn.addActionListener(e -> {
                fadeAlpha += 25;
                if (fadeAlpha >= 255) {
                    fadeAlpha = 255;
                    currentMapIndex = (currentMapIndex + 1) % 2;
                    setupPlots();
                    ((Timer)e.getSource()).stop();

                    Timer fadeOut = new Timer(50, ev -> {
                        fadeAlpha -= 25;
                        if (fadeAlpha <= 0) {
                            fadeAlpha = 0;
                            isFadingMap = false;
                            ((Timer)ev.getSource()).stop();
                        }
                        repaint();
                    });
                    fadeOut.start();
                }
                repaint();
            });
            fadeIn.start();
        }

        if (money >= 1500 && !gameEnded) {
            gameEnded = true;
            isFadingMap = true;
            fadeAlpha = 0;

            Timer fadeIn = new Timer(50, null);
            fadeIn.addActionListener(e -> {
                fadeAlpha += 25;
                if (fadeAlpha >= 255) {
                    fadeAlpha = 255;
                    ((Timer)e.getSource()).stop();
                    repaint();
                }
                repaint();
            });
            fadeIn.start();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (!gameEnded)
            g.drawImage(mapBackgrounds[currentMapIndex][currentSeasonIndex], 0, 0, getWidth(), getHeight(), this);

        for (Plot p : plots) g.drawImage(p.image, p.x, p.y, this);
        g.drawImage(characterImages[currentCharacterIndex], x, y, this);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Money: " + money, 20, 30);
        g.drawString("Season: " + (currentSeasonIndex==0?"Summer":"Winter"), 20, 60);
        g.drawString("Rice: " + riceSeeds + "  Berry: " + berrySeeds + "  Cabbage: " + cabbageSeeds, 20, 90);

        if (isFadingMap) {
            g.setColor(new Color(0, 0, 0, fadeAlpha));
            g.fillRect(0, 0, getWidth(), getHeight());
        } else if (isFadingSeason) {
            g.setColor(new Color(255, 255, 255, fadeAlpha / 3));
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        if (gameEnded) {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 150));
            g.drawString("END", getWidth() / 2 - 200, getHeight() / 2);
        }
    }

    @Override public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP -> upPressed = true;
            case KeyEvent.VK_DOWN -> downPressed = true;
            case KeyEvent.VK_LEFT -> leftPressed = true;
            case KeyEvent.VK_RIGHT -> rightPressed = true;
            case KeyEvent.VK_1 -> plantOrHarvest("rice");
            case KeyEvent.VK_2 -> plantOrHarvest("berry");
            case KeyEvent.VK_3 -> plantOrHarvest("cabbage");
        }
    }

    @Override public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP -> upPressed = false;
            case KeyEvent.VK_DOWN -> downPressed = false;
            case KeyEvent.VK_LEFT -> leftPressed = false;
            case KeyEvent.VK_RIGHT -> rightPressed = false;
        }
    }
    @Override public void keyTyped(KeyEvent e) {}

    private void plantOrHarvest(String crop) {
        if (gameEnded) return;

        Rectangle charRect = new Rectangle(x, y, characterWidth, characterHeight);
        for (Plot p : plots) {
            Rectangle plotRect = new Rectangle(p.x, p.y, 60, 60);
            if (charRect.intersects(plotRect)) {
                if (p.cropType == null) {
                    if ((crop.equals("rice") && riceSeeds > 0) ||
                        (crop.equals("berry") && berrySeeds > 0) ||
                        (crop.equals("cabbage") && cabbageSeeds > 0)) {
                        p.cropType = crop;
                        p.growth = 0;
                        p.plantedTime = System.currentTimeMillis();
                        switch (crop) {
                            case "rice" -> riceSeeds--;
                            case "berry" -> berrySeeds--;
                            case "cabbage" -> cabbageSeeds--;
                        }
                    }
                } else if (p.growth >= 100) {
                    int earn = switch (p.cropType) {
                        case "rice" -> 10;
                        case "berry" -> 30;
                        case "cabbage" -> 20;
                        default -> 0;
                    };
                    money += earn;
                    int newSeeds = random.nextInt(3) + 1;
                    switch (p.cropType) {
                        case "rice" -> riceSeeds += newSeeds;
                        case "berry" -> berrySeeds += newSeeds;
                        case "cabbage" -> cabbageSeeds += newSeeds;
                    }
                    p.cropType = null;
                    p.growth = 0;
                    p.image = plotEmpty;
                }
                break;
            }
        }
    }
}
