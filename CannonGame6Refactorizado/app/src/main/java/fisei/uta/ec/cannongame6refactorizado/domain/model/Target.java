package fisei.uta.ec.cannongame6refactorizado.domain.model;

public class Target extends GameElement {
    private final int hitReward;

    public Target(int color, int soundId, int hitReward, int x, int y,
                  int width, int length, float velocityY) {
        super(color, soundId, x, y, width, length, velocityY);
        this.hitReward = hitReward;
    }

    public int getHitReward() {
        return hitReward;
    }
}