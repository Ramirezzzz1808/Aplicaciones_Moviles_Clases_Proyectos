package fisei.uta.ec.doodlz5refactorizado.domain.model;

import android.graphics.Color;
import androidx.annotation.NonNull;

import java.util.Objects;

public class DrawingOptions {
    private int color;
    private float strokeWidth;

    public DrawingOptions() {
        this.color = Color.BLACK;
        this.strokeWidth = 5.0f;
    }

    public DrawingOptions(int color, float strokeWidth) {
        this.color = color;
        this.strokeWidth = strokeWidth;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public float getStrokeWidth() {
        return strokeWidth;
    }

    public void setStrokeWidth(float strokeWidth) {
        this.strokeWidth = strokeWidth;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DrawingOptions options = (DrawingOptions) o;
        return color == options.color && Float.compare(options.strokeWidth, strokeWidth) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(color, strokeWidth);
    }

    @NonNull
    @Override
    public String toString() {
        return "DrawingOptions{" +
                "color=" + color +
                ", strokeWidth=" + strokeWidth +
                '}';
    }
}