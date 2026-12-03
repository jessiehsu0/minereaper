package minereaper;

public interface IGame {
    void addObserver(GameObserver observer);
    void removeObserver(GameObserver observer);
}
