package fisei.uta.ec.cannongame6refactorizado.domain.model;

public class Cannon {
    private final int baseRadius;
    private final int barrelLength;
    private final int barrelWidth;
    private int barrelEndX;
    private int barrelEndY;
    private double barrelAngle;
    private Cannonball cannonball;

    public Cannon(int baseRadius, int barrelLength, int barrelWidth) {
        this.baseRadius = baseRadius;
        this.barrelLength = barrelLength;
        this.barrelWidth = barrelWidth;
        align(Math.PI / 2, 0);
    }

    public void align(double barrelAngle, int screenHeight) {
        this.barrelAngle = barrelAngle;
        this.barrelEndX = (int) (barrelLength * Math.sin(barrelAngle));
        this.barrelEndY = (int) (-barrelLength * Math.cos(barrelAngle)) + screenHeight / 2;
    }

    public Cannonball fireCannonball(float speedPercent, float radiusPercent,
                                     int soundId, int color,
                                     int screenWidth, int screenHeight) {
        int velocityX = (int) (speedPercent * screenWidth * Math.sin(barrelAngle));
        int velocityY = (int) (speedPercent * screenWidth * -Math.cos(barrelAngle));
        int radius = (int) (screenHeight * radiusPercent);

        cannonball = new Cannonball(
                color, soundId, -radius,
                screenHeight / 2 - radius, radius, velocityX, velocityY
        );
        return cannonball;
    }

    public Cannonball getCannonball() { return cannonball; }
    public void removeCannonball() { cannonball = null; }
    public int getBaseRadius() { return baseRadius; }
    public int getBarrelWidth() { return barrelWidth; }
    public int getBarrelEndX() { return barrelEndX; }
    public int getBarrelEndY() { return barrelEndY; }
}