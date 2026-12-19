package fisei.uta.ec.doodlz5refactorizado.presentation.viewmodel;

import android.content.Context;
import android.graphics.Bitmap;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import fisei.uta.ec.doodlz5refactorizado.data.repository.ImageRepository;
import fisei.uta.ec.doodlz5refactorizado.domain.model.DrawingOptions;
import fisei.uta.ec.doodlz5refactorizado.domain.repository.DrawingRepository;

public class DoodleViewModel extends ViewModel {
    private final DrawingRepository drawingRepository;
    private final MutableLiveData<DrawingOptions> optionsLiveData;
    private final MutableLiveData<Boolean> dialogOnScreenLiveData;

    public DoodleViewModel(@NonNull Context context) {
        super();
        this.drawingRepository = new ImageRepository(context);
        this.optionsLiveData = new MutableLiveData<>(new DrawingOptions());
        this.dialogOnScreenLiveData = new MutableLiveData<>(false);
    }

    public LiveData<DrawingOptions> getOptions() {
        return optionsLiveData;
    }

    public LiveData<Boolean> isDialogOnScreen() {
        return dialogOnScreenLiveData;
    }

    public void setDialogOnScreen(boolean visible) {
        dialogOnScreenLiveData.setValue(visible);
    }

    public void setDrawingColor(int color) {
        DrawingOptions current = optionsLiveData.getValue();
        if (current != null) {
            optionsLiveData.setValue(new DrawingOptions(color, current.getStrokeWidth()));
        }
    }

    public void setLineWidth(float width) {
        DrawingOptions current = optionsLiveData.getValue();
        if (current != null) {
            optionsLiveData.setValue(new DrawingOptions(current.getColor(), width));
        }
    }

    public boolean saveImage(Bitmap bitmap) {
        return drawingRepository.saveImage(bitmap);
    }

    public boolean printImage(Bitmap bitmap) {
        return drawingRepository.printImage(bitmap);
    }
}