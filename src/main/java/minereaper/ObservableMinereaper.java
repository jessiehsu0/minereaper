package minereaper;

import minereaper.player.ComputerPlayer;
import minereaper.player.HumanPlayer;
import minereaper.player.Player;
import minereaper.powerup.PowerUpEvent;
import minereaper.powerup.PowerUpListener;

import java.util.ArrayList;
import java.util.List;

public class ObservableMinereaper extends Minereaper implements PowerUpListener {
    private final List<GameObserver> observers = new ArrayList<>();
    private final HumanPlayer human;
    private final ComputerPlayer computer;
    private boolean gameOverNotified = false;

    public ObservableMinereaper(HumanPlayer humanPlayer, ComputerPlayer computerOpponent) {
        super(humanPlayer, computerOpponent);
        this.human = humanPlayer;
        this.computer = computerOpponent;

        this.human.setPowerUpListener(this);
        this.computer.setPowerUpListener(this);
    }

    @Override
    public void onPowerUpActivated(PowerUpEvent event) {
        notifyPowerUpActivated(event);
    }

    public void addObserver(GameObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }

    public void notifyBoardUpdated(String message) {
        for (GameObserver observer : observers) {
            observer.onBoardUpdated(this, message);
        }
    }

    public void notifyPowerUpActivated(PowerUpEvent event) {
        for (GameObserver observer : List.copyOf(observers)) {
            observer.onPowerUpActivated(this, event);
        }
    }

    private String formatMoveMessage(Player player, String fallbackLabel) {
        int[] coords = player.getLastMoveCoords();
        String location = (coords != null) ? "(" + coords[0] + ", " + coords[1] + ")" : fallbackLabel;
        if (player.isDefeated()) {
            return "BOOM! " + player.getName() + " hit a mine at " + location + "!";
        }
        return player.getName() + " revealed tile " + location + ".";
    }

    public void notifyGameOverIfNeeded() {
        if (gameOverNotified || !isOver()) {
            return;
        }
        gameOverNotified = true;
        Player winner = getWinner();

        String loserMessage = "";
        if (human.isDefeated() && computer.isDefeated()) {
            loserMessage = "Both players hit mines.";
        } else if (human.isDefeated()) {
            int[] c = human.getLastMoveCoords();
            loserMessage = human.getName() + " hit a mine"
                    + (c != null ? " at (" + c[0] + ", " + c[1] + ")" : "") + ".";
        } else if (computer.isDefeated()) {
            int[] c = computer.getLastMoveCoords();
            loserMessage = computer.getName() + " hit a mine"
                    + (c != null ? " at (" + c[0] + ", " + c[1] + ")" : "") + ".";
        }

        String winnerPart = (winner != null) ? winner.getName() + " won!" : "Game over — no winner!";
        String fullMessage = loserMessage.isBlank() ? winnerPart : loserMessage + " " + winnerPart;

        for (GameObserver observer : observers) {
            observer.onGameOver(this, winner, fullMessage);
        }
    }

    public void stepTurn(String lastHumanActionMessage) {
        if (isOver()) {
            notifyGameOverIfNeeded();
            return;
        }

        if (!human.isDefeated()) {
            human.makeMove(computer);
        }
        String humanMessage = formatMoveMessage(human, lastHumanActionMessage);

        if (isOver()) {
            notifyBoardUpdated(lastHumanActionMessage);
            notifyGameOverIfNeeded();
            return;
        }

        String computerMessage = "";
        if (!computer.isDefeated()) {
            computer.makeMove(human);
            computerMessage = formatMoveMessage(computer, "unknown tile");
        }

        String combinedMessage = computerMessage.isBlank() ? humanMessage : humanMessage + " | " + computerMessage;

        notifyBoardUpdated(combinedMessage);
        notifyGameOverIfNeeded();
    }
}
