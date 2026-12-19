package fisei.uta.ec.doodlz5refactorizado.domain.model;

import android.graphics.Path;

public class DrawingPath {
    private final Path path;
    private final int color;
    private final float strokeWidth;

    public DrawingPath(Path path, int color, float strokeWidth) {
        this.path = path;
        this.color = color;
        this.strokeWidth = strokeWidth;
    }

    public Path getPath() {
        return path;
    }

    public int getColor() {
        return color;
    }

    public float getStrokeWidth() {
        return strokeWidth;
    }
}