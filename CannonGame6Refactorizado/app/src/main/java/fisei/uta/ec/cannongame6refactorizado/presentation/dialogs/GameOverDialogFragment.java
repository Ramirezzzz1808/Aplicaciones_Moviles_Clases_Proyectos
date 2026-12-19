package fisei.uta.ec.cannongame6refactorizado.presentation.dialogs;

import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import fisei.uta.ec.cannongame6refactorizado.R;

public class GameOverDialogFragment extends DialogFragment {

    public interface GameOverDialogListener {
        void onResetGame();
    }

    private static final String ARG_MESSAGE_ID = "messageId";
    private static final String ARG_SHOTS_FIRED = "shotsFired";
    private static final String ARG_TOTAL_TIME = "totalTime";

    private GameOverDialogListener listener;

    // Constructor público vacío requerido por el FragmentManager
    public GameOverDialogFragment() { }

    public static GameOverDialogFragment newInstance(
            int messageId, int shotsFired, double totalElapsedTime) {
        GameOverDialogFragment fragment = new GameOverDialogFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_MESSAGE_ID, messageId);
        args.putInt(ARG_SHOTS_FIRED, shotsFired);
        args.putDouble(ARG_TOTAL_TIME, totalElapsedTime);
        fragment.setArguments(args);
        return fragment;
    }

    public void setGameOverDialogListener(GameOverDialogListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Bundle args = getArguments();
        int messageId = args != null ? args.getInt(ARG_MESSAGE_ID) : R.string.lose;
        int shotsFired = args != null ? args.getInt(ARG_SHOTS_FIRED) : 0;
        double totalElapsedTime = args != null ? args.getDouble(ARG_TOTAL_TIME) : 0.0;

        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        builder.setTitle(messageId);
        builder.setMessage(getString(R.string.results_format, shotsFired, totalElapsedTime));
        builder.setPositiveButton(R.string.reset_game, (dialog, which) -> {
            if (listener != null) {
                listener.onResetGame();
            }
        });

        setCancelable(false);
        return builder.create();
    }
}