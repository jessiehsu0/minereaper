package minereaper;

import minereaper.player.MediumComputerPlayerStrategy;
import minereaper.player.HumanPlayerStrategy;
import minereaper.player.PlayerStrategy;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

public class Minereaper {
    static Logger logger = org.slf4j.LoggerFactory.getLogger(Minereaper.class);

    private final HumanPlayerStrategy humanPlayer;
    private final PlayerStrategy computerOpponent;
    private final List<GameObserver> observers = new ArrayList<>();

    private int turnCount = 0;

    public Minereaper(HumanPlayerStrategy humanPlayer, PlayerStrategy computerOpponent) {
        this.humanPlayer = humanPlayer;
        this.computerOpponent = computerOpponent;
    }

    @Override
    public String toString() {
        return humanPlayer.getName() + "'s Board:\n" + humanPlayer.getGrid().toString() +
                computerOpponent.getName() + "'s Board:\n" + computerOpponent.getGrid().toString() +
                humanPlayer.getGrid().toDebugString() +
                computerOpponent.getGrid().toDebugString();
    }

    public void play() {
        logger.info("Minereaper: Starting...");
        logger.info(this.toString());
        while (!isOver()) {
            turnCount++;
            logger.info("Minereaper: turn " + turnCount + "\n");
            playTurn();
            logger.info(this.toString());
        }
        if (getWinner() != null)
            logger.info(getWinner().getName() + " won!");
        else {
            logger.info("No one won!");
        }
    }

    private void playTurn() {
        executeHumanTurn();
        if (isOver()) return;
        executeComputerTurn();
    }

    private void executeHumanTurn() {
        if (!humanPlayer.isDefeated()) {
            humanPlayer.makeMove(computerOpponent);
        }
    }

    private void executeComputerTurn() {
        if (!computerOpponent.isDefeated()) {
            computerOpponent.makeMove(humanPlayer);
        }
    }

    public PlayerStrategy getWinner() {
        if (computerOpponent.isDefeated() && !humanPlayer.isDefeated()) {
            return humanPlayer;
        } else if (humanPlayer.isDefeated() && !computerOpponent.isDefeated()) {
            return computerOpponent;
        } else {
            return null;
        }
    }

    public boolean isOver() {
        return humanPlayer.isDefeated() || computerOpponent.isDefeated();
    }
}
