package fisei.uta.ec.cannongame6refactorizado.domain.model;

public class Cannonball extends GameElement {
    private float velocityX;
    private boolean onScreen;

    public Cannonball(int color, int soundId, int x, int y,
                      int radius, float velocityX, float velocityY) {
        super(color, soundId, x, y, 2 * radius, 2 * radius, velocityY);
        this.velocityX = velocityX;
        this.onScreen = true;
    }

    public int getRadius() {
        return getWidth() / 2;
    }

    public boolean collidesWith(GameElement element) {
        return intersects(element) && velocityX > 0;
    }

    public boolean isOnScreen() {
        return onScreen;
    }

    public void reverseVelocityX() {
        velocityX *= -1;
    }

    public void update(double interval, int screenWidth, int screenHeight) {
        super.update(interval, screenHeight);
        setX(getX() + (int) (velocityX * interval));

        if (getY() < 0 || getX() < 0 ||
                getY() + getLength() > screenHeight ||
                getX() + getWidth() > screenWidth) {
            onScreen = false;
        }
    }

    public float getVelocityX() { return velocityX; }
}