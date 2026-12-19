package fisei.uta.ec.doodlz5refactorizado.data.repository;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.provider.MediaStore;
import androidx.annotation.NonNull;
import androidx.print.PrintHelper;

import fisei.uta.ec.doodlz5refactorizado.domain.repository.DrawingRepository;

public class ImageRepository implements DrawingRepository {
    private final Context context;

    public ImageRepository(@NonNull Context context) {
        // Mantenemos la referencia al contexto exacto que nos pasan (Activity)
        this.context = context;
    }

    @Override
    public boolean saveImage(Bitmap bitmap) {
        if (bitmap == null) return false;
        try {
            String name = "Doodlz_" + System.currentTimeMillis() + ".jpg";
            String location = MediaStore.Images.Media.insertImage(
                    context.getContentResolver(), bitmap, name, "Doodlz Drawing");
            return location != null;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean printImage(Bitmap bitmap) {
        if (bitmap == null) return false;

        try {
            if (PrintHelper.systemSupportsPrint()) {
                // PrintHelper requiere obligatoriamente un contexto de Activity con interfaz visual
                PrintHelper printHelper = new PrintHelper(context);
                printHelper.setScaleMode(PrintHelper.SCALE_MODE_FIT);
                printHelper.printBitmap("Doodlz Image", bitmap);
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        return false;
    }
}