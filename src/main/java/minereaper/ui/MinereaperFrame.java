package minereaper.ui;

import minereaper.*;
import minereaper.player.*;
import minereaper.powerup.PowerUpEvent;
import minereaper.tile.Tile;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.Set;

import javax.swing.border.Border;

public class MinereaperFrame extends JFrame implements GameObserver {
    private ObservableMinereaper game;
    private HumanPlayerStrategy human;
    private ComputerPlayerStrategy computer;
    private Difficulty currentDifficulty = Difficulty.EASY;
    private JLabel computerBoardLabel;
    private Tile lastComputerPick = null;
    private final GameResetAction resetAction;
    private final JButton restartButton = new JButton("Restart");

    private final JLabel statusLabel = new JLabel("Your turn — click a tile on your board");
    private final JComboBox<Difficulty> difficultyComboBox = new JComboBox<>(Difficulty.values());
    private final JTextArea logArea = new JTextArea(7, 50);
    private final JCheckBox flagModeCheckBox = new JCheckBox("Flag Mode");
    private final JCheckBox debugViewCheckBox = new JCheckBox("Debug View");

    private JPanel humanGridPanel;
    private JPanel computerGridPanel;
    private JButton[][] humanButtons;
    private JButton[][] computerButtons;

    private final Set<Tile> highlightedHumanTiles = new HashSet<>();
    private final Set<Tile> highlightedComputerTiles = new HashSet<>();
    private Color highlightColor = Color.CYAN;
    private static final Color UNREVEALED_BG = new Color(238, 241, 245);
    private static final Color REVEALED_SAFE_BG = new Color(210, 216, 224);
    private static final Color REVEALED_MINE_BG = new Color(235, 110, 110);
    private static final Color FLAG_BG = new Color(255, 243, 196);
    private static final Color COMPUTER_PICK_COLOR = new Color(110, 75, 195);

    public MinereaperFrame(
            ObservableMinereaper game,
            HumanPlayerStrategy human,
            ComputerPlayerStrategy computer,
            GameResetAction resetAction
    ) {
        super("Minereaper");
        this.game = game;
        this.human = human;
        this.computer = computer;
        this.resetAction = resetAction;

        this.game.addObserver(this);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildBoardsPanel(), BorderLayout.CENTER);
        add(buildLogPanel(), BorderLayout.SOUTH);

        buildBoardButtons();
        refreshBoards();
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout(8, 4));
        topBar.setBorder(BorderFactory.createEmptyBorder(6, 12, 0, 12));

        JPanel controlsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        controlsRow.add(new JLabel("Difficulty:"));
        controlsRow.add(difficultyComboBox);
        controlsRow.add(flagModeCheckBox);
        controlsRow.add(debugViewCheckBox);
        controlsRow.add(restartButton);

        difficultyComboBox.addActionListener(e -> {
            Difficulty selected = (Difficulty) difficultyComboBox.getSelectedItem();
            if (selected != null && selected != currentDifficulty) {
                currentDifficulty = selected;
                restartGame();
            }
        });

        debugViewCheckBox.addActionListener(_ -> refreshBoards());
        restartButton.addActionListener(_ -> restartGame());

        topBar.add(controlsRow, BorderLayout.NORTH);
        topBar.add(statusLabel, BorderLayout.SOUTH);
        return topBar;
    }

    private JPanel buildBoardsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 16, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        JPanel leftWrapper = new JPanel(new BorderLayout(0, 6));
        leftWrapper.add(new JLabel(human.getName() + "'s Board", SwingConstants.CENTER), BorderLayout.NORTH);
        humanGridPanel = new JPanel();
        leftWrapper.add(humanGridPanel, BorderLayout.CENTER);

        JPanel rightWrapper = new JPanel(new BorderLayout(0, 6));
        computerBoardLabel = new JLabel(computer.getName() + "'s Board", SwingConstants.CENTER);
        rightWrapper.add(computerBoardLabel, BorderLayout.NORTH);
        computerGridPanel = new JPanel();
        rightWrapper.add(computerGridPanel, BorderLayout.CENTER);

        panel.add(leftWrapper);
        panel.add(rightWrapper);
        return panel;
    }

    private JScrollPane buildLogPanel() {
        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        return new JScrollPane(logArea);
    }

    private void buildBoardButtons() {
        Grid hGrid = human.getGrid();
        Grid cGrid = computer.getGrid();

        humanGridPanel.removeAll();
        humanGridPanel.setLayout(new GridLayout(hGrid.getHeight(), hGrid.getWidth(), 2, 2));
        humanButtons = new JButton[hGrid.getWidth()][hGrid.getHeight()];

        for (int y = 0; y < hGrid.getHeight(); y++) {
            for (int x = 0; x < hGrid.getWidth(); x++) {
                final int tx = x;
                final int ty = y;
                JButton btn = new JButton();
                btn.setPreferredSize(new Dimension(36, 36));
                btn.setMargin(new Insets(0, 0, 0, 0));
                btn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));

                btn.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (game.isOver() || human.isDefeated()) return;
                        boolean toggleFlag = SwingUtilities.isRightMouseButton(e) || flagModeCheckBox.isSelected();
                        onHumanTileClicked(tx, ty, toggleFlag);
                    }
                });

                humanButtons[x][y] = btn;
                humanGridPanel.add(btn);
            }
        }

        computerGridPanel.removeAll();
        computerGridPanel.setLayout(new GridLayout(cGrid.getHeight(), cGrid.getWidth(), 2, 2));
        computerButtons = new JButton[cGrid.getWidth()][cGrid.getHeight()];

        for (int y = 0; y < cGrid.getHeight(); y++) {
            for (int x = 0; x < cGrid.getWidth(); x++) {
                JButton btn = new JButton();
                btn.setPreferredSize(new Dimension(36, 36));
                btn.setMargin(new Insets(0, 0, 0, 0));
                btn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
                btn.setEnabled(false);
                computerButtons[x][y] = btn;
                computerGridPanel.add(btn);
            }
        }
    }

    private void onHumanTileClicked(int x, int y, boolean toggleFlag) {
        Grid hGrid = human.getGrid();
        Tile tile = hGrid.getTile(x, y);

        if (toggleFlag) {
            if (!tile.isRevealed()) {
                hGrid.toggleFlagTile(x, y);
                game.notifyBoardUpdated(human.getName() + " toggled flag at (" + x + ", " + y + ")");
            }
            return;
        }

        if (tile.isRevealed() || tile.isFlagged()) {
            return;
        }

        highlightedHumanTiles.clear();
        highlightedComputerTiles.clear();

        human.setPendingMove(x, y);
        game.stepTurn(human.getName() + " clicked (" + x + ", " + y + ")");
    }

    private void restartGame() {
        if (resetAction == null) return;

        this.game.removeObserver(this);

        GameResetAction.GameSession nextSession = resetAction.createNewGame(currentDifficulty);
        this.game = nextSession.game();
        this.human = nextSession.human();
        this.computer = nextSession.computer();
        this.game.addObserver(this);

        computerBoardLabel.setText(computer.getName() + "'s Board");

        highlightedHumanTiles.clear();
        highlightedComputerTiles.clear();
        lastComputerPick = null;
        flagModeCheckBox.setSelected(false);
        logArea.setText("");
        statusLabel.setText("Your turn — click a tile on your board");

        buildBoardButtons();
        refreshBoards();
        logArea.append("New game started! Click a tile on your board to begin.\n");
        pack();
    }

    private void refreshBoards() {
        boolean debug = debugViewCheckBox.isSelected();
        renderGrid(human.getGrid(), humanButtons, highlightedHumanTiles, debug, true);
        renderGrid(computer.getGrid(), computerButtons, highlightedComputerTiles, debug, false);
    }

    private void renderGrid(Grid grid, JButton[][] buttons, Set<Tile> highlightedTiles, boolean debug, boolean allowClick) {
        Border defaultBorder = UIManager.getBorder("Button.border");
        Border powerUpBorder = BorderFactory.createLineBorder(highlightColor, 2);
        Border computerPickBorder = BorderFactory.createLineBorder(COMPUTER_PICK_COLOR, 2);

        for (int y = 0; y < grid.getHeight(); y++) {
            for (int x = 0; x < grid.getWidth(); x++) {
                Tile tile = grid.getTile(x, y);
                JButton btn = buttons[x][y];

                btn.setOpaque(true);
                btn.setContentAreaFilled(true);

                if (highlightedTiles.contains(tile)) {
                    btn.setBorder(powerUpBorder);
                } else if (grid == computer.getGrid() && tile == lastComputerPick) {
                    btn.setBorder(computerPickBorder);
                } else {
                    btn.setBorder(defaultBorder);
                }

                if (debug) {
                    btn.setText(tile.toDebugString());
                    btn.setBackground(tile.isMine() ? REVEALED_MINE_BG : REVEALED_SAFE_BG);
                    btn.setEnabled(allowClick && !game.isOver());
                } else if (tile.isRevealed()) {
                    if (tile.isMine()) {
                        btn.setText("*");
                        btn.setBackground(REVEALED_MINE_BG);
                    } else {
                        int adj = tile.getAdjacentMines();
                        btn.setText(adj == 0 ? "" : String.valueOf(adj));
                        btn.setBackground(REVEALED_SAFE_BG);
                    }
                    btn.setEnabled(false);
                } else if (tile.isFlagged()) {
                    btn.setText("F");
                    btn.setBackground(FLAG_BG);
                    btn.setEnabled(allowClick && !game.isOver());
                } else {
                    btn.setText("");
                    btn.setBackground(UNREVEALED_BG);
                    btn.setEnabled(allowClick && !game.isOver());
                }
            }
        }
    }

    @Override
    public void onBoardUpdated(Minereaper observedGame, String eventMessage) {
        SwingUtilities.invokeLater(() -> {
            int[] compCoords = computer.getLastMoveCoords();
            if (compCoords != null) {
                lastComputerPick = computer.getGrid().getTile(compCoords[0], compCoords[1]);
            }

            refreshBoards();

            if (!observedGame.isOver()) {
                if (eventMessage != null && !eventMessage.isBlank()) {
                    if (eventMessage.contains("BOOM!") || eventMessage.contains("KABOOM!") || !statusLabel.getText().startsWith("[POWER-UP]")) {
                        setStatus(eventMessage);
                    }
                } else if (!statusLabel.getText().startsWith("[POWER-UP]")) {
                    setStatus("Your turn — click a tile on your board");
                }
            }

            if (eventMessage != null && !eventMessage.isBlank()) {
                logArea.append(eventMessage + "\n");
                logArea.setCaretPosition(logArea.getDocument().getLength());
            }
        });
    }

    private void setStatus(String text) {
        statusLabel.setText(text);
        statusLabel.revalidate();
        statusLabel.repaint();
    }

    @Override
    public void onPowerUpActivated(Minereaper observedGame, PowerUpEvent event) {
        SwingUtilities.invokeLater(() -> {
            highlightColor = "Radar Scan".equals(event.powerUpName()) ? new Color(0, 150, 200) : new Color(210, 90, 0);
            if (event.affectedGrid() == human.getGrid()) {
                highlightedHumanTiles.addAll(event.affectedTiles());
            } else if (event.affectedGrid() == computer.getGrid()) {
                highlightedComputerTiles.addAll(event.affectedTiles());
            }

            refreshBoards();
            statusLabel.setText("[POWER-UP] " + event.message());
            logArea.append("[POWER-UP] " + event.message() + "\n");
        });
    }

    @Override
    public void onGameOver(Minereaper game, PlayerStrategy winner, String summaryMessage) {
        SwingUtilities.invokeLater(() -> {
            refreshBoards();
            statusLabel.setText(summaryMessage);
            logArea.append("=== " + summaryMessage + " ===\n");
        });
    }
}
