package fisei.uta.ec.doodlz5refactorizado.presentation.dialogs;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import fisei.uta.ec.doodlz5refactorizado.R;
import fisei.uta.ec.doodlz5refactorizado.presentation.view.MainActivityFragment;
import fisei.uta.ec.doodlz5refactorizado.presentation.viewmodel.DoodleViewModel;

public class LineWidthDialogFragment extends DialogFragment {
    private SeekBar widthSeekBar;
    private DoodleViewModel viewModel;

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        View view = requireActivity().getLayoutInflater().inflate(R.layout.fragment_line_width, null);
        builder.setView(view);
        builder.setTitle(R.string.title_line_width_dialog);

        widthSeekBar = view.findViewById(R.id.widthSeekBar);

        viewModel = new ViewModelProvider(
                requireActivity(),
                ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().getApplication())
        ).get(DoodleViewModel.class);

        if (viewModel.getOptions().getValue() != null) {
            widthSeekBar.setProgress((int) viewModel.getOptions().getValue().getStrokeWidth());
        }

        builder.setPositiveButton(R.string.button_set_line_width, (dialog, id) -> {
            int width = widthSeekBar.getProgress();
            // Asegurar que el grosor de línea nunca sea 0
            if (width < 1) {
                width = 1;
            }
            viewModel.setLineWidth(width);
        });

        return builder.create();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        MainActivityFragment fragment = (MainActivityFragment) getParentFragment();
        if (fragment != null) {
            fragment.setDialogOnScreen(true);
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        MainActivityFragment fragment = (MainActivityFragment) getParentFragment();
        if (fragment != null) {
            fragment.setDialogOnScreen(false);
        }
    }
}