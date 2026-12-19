package fisei.uta.ec.cannongame6refactorizado.domain.model;

public class GameElement {
    private int color;
    private int soundId;
    private int x;
    private int y;
    private int width;
    private int length;
    private float velocityY;

    public GameElement(int color, int soundId, int x, int y,
                       int width, int length, float velocityY) {
        this.color = color;
        this.soundId = soundId;
        this.x = x;
        this.y = y;
        this.width = width;
        this.length = length;
        this.velocityY = velocityY;
    }

    public void update(double interval, int screenHeight) {
        y += (int) (velocityY * interval);
        if ((y < 0 && velocityY < 0) || (y + length > screenHeight && velocityY > 0)) {
            velocityY *= -1;
        }
    }

    public boolean intersects(GameElement other) {
        return this.x < other.x + other.width &&
                this.x + this.width > other.x &&
                this.y < other.y + other.length &&
                this.y + this.length > other.y;
    }

    // Getters y Setters
    public int getColor() { return color; }
    public int getSoundId() { return soundId; }
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
    public int getWidth() { return width; }
    public int getLength() { return length; }
    public float getVelocityY() { return velocityY; }
    public void setVelocityY(float velocityY) { this.velocityY = velocityY; }
}