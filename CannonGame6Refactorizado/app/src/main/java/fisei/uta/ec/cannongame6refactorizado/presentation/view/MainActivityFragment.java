package fisei.uta.ec.cannongame6refactorizado.presentation.view;

import android.media.AudioManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import fisei.uta.ec.cannongame6refactorizado.R;
import fisei.uta.ec.cannongame6refactorizado.presentation.customview.CannonView;
import fisei.uta.ec.cannongame6refactorizado.presentation.dialogs.GameOverDialogFragment;
import fisei.uta.ec.cannongame6refactorizado.presentation.viewmodel.CannonGameViewModel;

public class MainActivityFragment extends Fragment {

    private CannonView cannonView;
    private CannonGameViewModel viewModel;
    private boolean dialogIsDisplayed = false;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_main, container, false);
        cannonView = view.findViewById(R.id.cannonView);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        requireActivity().setVolumeControlStream(AudioManager.STREAM_MUSIC);

        viewModel = new ViewModelProvider(this).get(CannonGameViewModel.class);
        cannonView.setViewModel(viewModel);

        viewModel.getGameEndedEvent().observe(getViewLifecycleOwner(), isEnded -> {
            if (isEnded != null && isEnded && !dialogIsDisplayed) {
                cannonView.stopGame();
                Integer msgId = viewModel.getGameResultMsgId().getValue();
                showGameOverDialog(msgId != null ? msgId : R.string.lose);
            }
        });

        cannonView.post(() -> {
            cannonView.startThread();
            hideSystemBars();
        });
    }

    private void showGameOverDialog(final int messageId) {
        dialogIsDisplayed = true;
        showSystemBars();

        GameOverDialogFragment gameResult = GameOverDialogFragment.newInstance(
                messageId,
                viewModel.getShotsFired(),
                viewModel.getTotalElapsedTime()
        );

        gameResult.setGameOverDialogListener(() -> {
            dialogIsDisplayed = false;
            viewModel.newGame();
            cannonView.startThread();
            hideSystemBars();
        });

        gameResult.show(getParentFragmentManager(), "results");
    }

    private void hideSystemBars() {
        if (getActivity() == null) return;
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(
                getActivity().getWindow(), getActivity().getWindow().getDecorView());
        if (controller != null) {
            controller.setSystemBarsBehavior(
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            controller.hide(WindowInsetsCompat.Type.systemBars());
        }
    }

    private void showSystemBars() {
        if (getActivity() == null) return;
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(
                getActivity().getWindow(), getActivity().getWindow().getDecorView());
        if (controller != null) {
            controller.show(WindowInsetsCompat.Type.systemBars());
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (cannonView != null) {
            cannonView.stopGame();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (viewModel != null) {
            viewModel.releaseResources();
        }
    }
}