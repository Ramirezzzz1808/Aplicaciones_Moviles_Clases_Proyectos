package fisei.uta.ec.doodlz5refactorizado.domain.repository;

import android.graphics.Bitmap;

public interface DrawingRepository {
    boolean saveImage(Bitmap bitmap);
    boolean printImage(Bitmap bitmap);
}