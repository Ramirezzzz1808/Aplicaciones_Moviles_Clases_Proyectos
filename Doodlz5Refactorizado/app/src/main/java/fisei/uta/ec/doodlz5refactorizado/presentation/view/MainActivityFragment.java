package fisei.uta.ec.doodlz5refactorizado.presentation.view;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.MenuHost;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import fisei.uta.ec.doodlz5refactorizado.R;
import fisei.uta.ec.doodlz5refactorizado.presentation.customview.DoodleView;
import fisei.uta.ec.doodlz5refactorizado.presentation.dialogs.ColorDialogFragment;
import fisei.uta.ec.doodlz5refactorizado.presentation.dialogs.EraseImageDialogFragment;
import fisei.uta.ec.doodlz5refactorizado.presentation.dialogs.LineWidthDialogFragment;
import fisei.uta.ec.doodlz5refactorizado.presentation.viewmodel.DoodleViewModel;

public class MainActivityFragment extends Fragment {

    private DoodleView doodleView;
    private DoodleViewModel viewModel;

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private float acceleration;
    private float currentAcceleration;
    private float lastAcceleration;
    private static final int ACCELERATION_THRESHOLD = 100000;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    executeSave();
                } else {
                    Toast.makeText(getContext(), R.string.message_error_saving, Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_main, container, false);

        doodleView = view.findViewById(R.id.doodleView);
        acceleration = 0.00f;
        currentAcceleration = SensorManager.GRAVITY_EARTH;
        lastAcceleration = SensorManager.GRAVITY_EARTH;

        Context context = requireContext();
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Instanciación limpia compartiendo la Activity para soporte de PrintHelper
        viewModel = new ViewModelProvider(
                requireActivity(),
                new ViewModelProvider.Factory() {
                    @NonNull
                    @Override
                    @SuppressWarnings("unchecked")
                    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                        return (T) new DoodleViewModel(requireActivity());
                    }
                }
        ).get(DoodleViewModel.class);

        viewModel.getOptions().observe(getViewLifecycleOwner(), options -> {
            if (options != null) {
                doodleView.setDrawingColor(options.getColor());
                doodleView.setLineWidth(options.getStrokeWidth());
            }
        });

        setupMenu();
    }

    private void setupMenu() {
        MenuHost menuHost = requireActivity();
        menuHost.addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.menu, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                int id = menuItem.getItemId();

                if (id == R.id.color) {
                    ColorDialogFragment colorDialog = new ColorDialogFragment();
                    colorDialog.show(getChildFragmentManager(), "color dialog");
                    return true;
                } else if (id == R.id.line_width) {
                    LineWidthDialogFragment widthDialog = new LineWidthDialogFragment();
                    widthDialog.show(getChildFragmentManager(), "line width dialog");
                    return true;
                } else if (id == R.id.delete) {
                    confirmErase();
                    return true;
                } else if (id == R.id.save) {
                    saveImage();
                    return true;
                } else if (id == R.id.print) {
                    printImage();
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    @Override
    public void onResume() {
        super.onResume();
        enableAccelerometerListening();
    }

    private void enableAccelerometerListening() {
        if (sensorManager != null && accelerometer != null) {
            sensorManager.registerListener(sensorEventListener,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        disableAccelerometerListening();
    }

    private void disableAccelerometerListening() {
        if (sensorManager != null && accelerometer != null) {
            sensorManager.unregisterListener(sensorEventListener);
        }
    }

    private final SensorEventListener sensorEventListener = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent event) {
            Boolean dialogOnScreen = viewModel.isDialogOnScreen().getValue();
            if (dialogOnScreen == null || !dialogOnScreen) {
                float x = event.values[0];
                float y = event.values[1];
                float z = event.values[2];

                lastAcceleration = currentAcceleration;
                currentAcceleration = x * x + y * y + z * z;
                acceleration = currentAcceleration * (currentAcceleration - lastAcceleration);

                if (acceleration > ACCELERATION_THRESHOLD) {
                    confirmErase();
                }
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {}
    };

    private void confirmErase() {
        EraseImageDialogFragment fragment = new EraseImageDialogFragment();
        fragment.show(getChildFragmentManager(), "erase dialog");
    }

    private void saveImage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            executeSave();
            return;
        }

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            if (shouldShowRequestPermissionRationale(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                new AlertDialog.Builder(requireContext())
                        .setMessage(R.string.permission_explanation)
                        .setPositiveButton(android.R.string.ok, (dialog, which) ->
                                requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE))
                        .create()
                        .show();
            } else {
                requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            }
        } else {
            executeSave();
        }
    }

    private void executeSave() {
        boolean success = viewModel.saveImage(doodleView.getBitmap());
        int messageRes = success ? R.string.message_saved : R.string.message_error_saving;
        Toast.makeText(getContext(), messageRes, Toast.LENGTH_SHORT).show();
    }

    private void printImage() {
        boolean success = viewModel.printImage(doodleView.getBitmap());
        if (!success) {
            Toast.makeText(getContext(), R.string.message_cannot_print, Toast.LENGTH_SHORT).show();
        }
    }

    public DoodleView getDoodleView() {
        return doodleView;
    }

    public void setDialogOnScreen(boolean visible) {
        viewModel.setDialogOnScreen(visible);
    }
}