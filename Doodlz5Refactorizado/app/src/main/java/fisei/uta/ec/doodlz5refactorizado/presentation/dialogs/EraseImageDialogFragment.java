package fisei.uta.ec.doodlz5refactorizado.presentation.dialogs;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import fisei.uta.ec.doodlz5refactorizado.R;
import fisei.uta.ec.doodlz5refactorizado.presentation.view.MainActivityFragment;

public class EraseImageDialogFragment extends DialogFragment {

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        builder.setMessage(R.string.message_erase);

        builder.setPositiveButton(R.string.button_erase, (dialog, id) -> {
            MainActivityFragment fragment = (MainActivityFragment) getParentFragment();
            if (fragment != null && fragment.getDoodleView() != null) {
                fragment.getDoodleView().clear();
            }
        });

        builder.setNegativeButton(android.R.string.cancel, null);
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