package fisei.uta.ec.cannongame6refactorizado.domain.model;

public class Blocker extends GameElement {
    private final int missPenalty;

    public Blocker(int color, int soundId, int missPenalty, int x, int y,
                   int width, int length, float velocityY) {
        super(color, soundId, x, y, width, length, velocityY);
        this.missPenalty = missPenalty;
    }

    public int getMissPenalty() {
        return missPenalty;
    }
}