package fisei.uta.ec.cannongame6refactorizado.presentation.viewmodel;

import android.app.Application;
import android.graphics.Color;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import fisei.uta.ec.cannongame6refactorizado.R;
import fisei.uta.ec.cannongame6refactorizado.data.repository.GameAudioRepositoryImpl;
import fisei.uta.ec.cannongame6refactorizado.domain.model.Blocker;
import fisei.uta.ec.cannongame6refactorizado.domain.model.Cannon;
import fisei.uta.ec.cannongame6refactorizado.domain.model.Cannonball;
import fisei.uta.ec.cannongame6refactorizado.domain.model.GameElement;
import fisei.uta.ec.cannongame6refactorizado.domain.model.Target;
import fisei.uta.ec.cannongame6refactorizado.domain.repository.GameAudioRepository;

public class CannonGameViewModel extends AndroidViewModel {

    public static final int MISS_PENALTY = 2;
    public static final int HIT_REWARD = 3;

    public static final float CANNON_BASE_RADIUS_PERCENT = 3.0f / 40;
    public static final float CANNON_BARREL_WIDTH_PERCENT = 3.0f / 40;
    public static final float CANNON_BARREL_LENGTH_PERCENT = 1.0f / 10;

    public static final float CANNONBALL_RADIUS_PERCENT = 3.0f / 80;
    public static final float CANNONBALL_SPEED_PERCENT = 3.0f / 2;

    public static final float TARGET_WIDTH_PERCENT = 1.0f / 40;
    public static final float TARGET_LENGTH_PERCENT = 3.0f / 20;
    public static final float TARGET_FIRST_X_PERCENT = 3.0f / 5;
    public static final float TARGET_SPACING_PERCENT = 1.0f / 60;
    public static final int TARGET_PIECES = 9;
    public static final float TARGET_MIN_SPEED_PERCENT = 3.0f / 4;
    public static final float TARGET_MAX_SPEED_PERCENT = 6.0f / 4;

    public static final float BLOCKER_WIDTH_PERCENT = 1.0f / 40;
    public static final float BLOCKER_LENGTH_PERCENT = 1.0f / 4;
    public static final float BLOCKER_X_PERCENT = 1.0f / 2;
    public static final float BLOCKER_SPEED_PERCENT = 1.0f;

    private final GameAudioRepository audioRepository;

    private Cannon cannon;
    private Blocker blocker;
    private List<Target> targets = new ArrayList<>();

    private int screenWidth;
    private int screenHeight;

    private double timeLeft;
    private int shotsFired;
    private double totalElapsedTime;
    private boolean gameOver = true;

    private final MutableLiveData<Boolean> gameEndedEvent = new MutableLiveData<>();
    private final MutableLiveData<Integer> gameResultMsgId = new MutableLiveData<>();

    public CannonGameViewModel(@NonNull Application application) {
        super(application);
        this.audioRepository = new GameAudioRepositoryImpl(application);
    }

    public void setScreenDimensions(int width, int height) {
        this.screenWidth = width;
        this.screenHeight = height;
    }

    public void newGame() {
        if (screenWidth == 0 || screenHeight == 0) return;

        cannon = new Cannon(
                (int) (CANNON_BASE_RADIUS_PERCENT * screenHeight),
                (int) (CANNON_BARREL_LENGTH_PERCENT * screenWidth),
                (int) (CANNON_BARREL_WIDTH_PERCENT * screenHeight)
        );

        // Alineación inicial mirando hacia adelante (horizontalmente)
        alignCannon(screenWidth, screenHeight / 2f);

        Random random = new Random();
        targets = new ArrayList<>();

        int targetX = (int) (TARGET_FIRST_X_PERCENT * screenWidth);
        int targetY = (int) ((0.5 - TARGET_LENGTH_PERCENT / 2) * screenHeight);

        for (int n = 0; n < TARGET_PIECES; n++) {
            double velocity = screenHeight * (random.nextDouble() *
                    (TARGET_MAX_SPEED_PERCENT - TARGET_MIN_SPEED_PERCENT) +
                    TARGET_MIN_SPEED_PERCENT);

            int color = (n % 2 == 0) ?
                    ContextCompat.getColor(getApplication(), R.color.dark) :
                    ContextCompat.getColor(getApplication(), R.color.light);

            velocity *= -1;

            targets.add(new Target(color, GameAudioRepositoryImpl.TARGET_SOUND_ID, HIT_REWARD, targetX, targetY,
                    (int) (TARGET_WIDTH_PERCENT * screenWidth),
                    (int) (TARGET_LENGTH_PERCENT * screenHeight),
                    (float) velocity));

            targetX += (TARGET_WIDTH_PERCENT + TARGET_SPACING_PERCENT) * screenWidth;
        }

        blocker = new Blocker(Color.BLACK, GameAudioRepositoryImpl.BLOCKER_SOUND_ID, MISS_PENALTY,
                (int) (BLOCKER_X_PERCENT * screenWidth),
                (int) ((0.5 - BLOCKER_LENGTH_PERCENT / 2) * screenHeight),
                (int) (BLOCKER_WIDTH_PERCENT * screenWidth),
                (int) (BLOCKER_LENGTH_PERCENT * screenHeight),
                (float) (BLOCKER_SPEED_PERCENT * screenHeight));

        timeLeft = 10;
        shotsFired = 0;
        totalElapsedTime = 0.0;
        gameOver = false;
    }

    public void alignCannon(float touchX, float touchY) {
        if (cannon == null || screenHeight == 0) return;

        double centerMinusY = (screenHeight / 2.0 - touchY);
        double angle = Math.atan2(touchX, centerMinusY);

        cannon.align(angle, screenHeight);
    }

    public void alignAndFireCannonball(float touchX, float touchY) {
        if (cannon == null || gameOver) return;

        alignCannon(touchX, touchY);

        if (cannon.getCannonball() == null || !cannon.getCannonball().isOnScreen()) {
            Cannonball ball = cannon.fireCannonball(
                    CANNONBALL_SPEED_PERCENT,
                    CANNONBALL_RADIUS_PERCENT,
                    GameAudioRepositoryImpl.CANNON_SOUND_ID,
                    Color.BLACK,
                    screenWidth,
                    screenHeight
            );
            audioRepository.playSound(ball.getSoundId());
            ++shotsFired;
        }
    }

    public void updatePositions(double elapsedTimeMS) {
        if (gameOver) return;

        double interval = elapsedTimeMS / 1000.0;
        totalElapsedTime += interval;

        if (cannon != null && cannon.getCannonball() != null) {
            cannon.getCannonball().update(interval, screenWidth, screenHeight);
        }

        if (blocker != null) {
            blocker.update(interval, screenHeight);
        }

        for (GameElement target : targets) {
            target.update(interval, screenHeight);
        }

        timeLeft -= interval;

        if (timeLeft <= 0) {
            timeLeft = 0.0;
            gameOver = true;
            gameResultMsgId.postValue(R.string.lose);
            gameEndedEvent.postValue(true);
        }

        if (targets.isEmpty()) {
            gameOver = true;
            gameResultMsgId.postValue(R.string.win);
            gameEndedEvent.postValue(true);
        }
    }

    public void testForCollisions() {
        if (cannon == null || gameOver) return;

        Cannonball cannonball = cannon.getCannonball();
        if (cannonball != null && cannonball.isOnScreen()) {
            for (int n = 0; n < targets.size(); n++) {
                Target target = targets.get(n);
                if (cannonball.collidesWith(target)) {
                    audioRepository.playSound(target.getSoundId());
                    timeLeft += target.getHitReward();
                    cannon.removeCannonball();
                    targets.remove(n);
                    break;
                }
            }
        } else {
            cannon.removeCannonball();
        }

        cannonball = cannon.getCannonball();
        if (cannonball != null && cannonball.collidesWith(blocker)) {
            audioRepository.playSound(blocker.getSoundId());
            cannonball.reverseVelocityX();
            timeLeft -= blocker.getMissPenalty();
        }
    }

    public void releaseResources() {
        audioRepository.release();
    }

    // Getters y LiveData
    public Cannon getCannon() { return cannon; }
    public Blocker getBlocker() { return blocker; }
    public List<Target> getTargets() { return targets; }
    public double getTimeLeft() { return timeLeft; }
    public int getShotsFired() { return shotsFired; }
    public double getTotalElapsedTime() { return totalElapsedTime; }
    public boolean isGameOver() { return gameOver; }
    public LiveData<Boolean> getGameEndedEvent() { return gameEndedEvent; }
    public LiveData<Integer> getGameResultMsgId() { return gameResultMsgId; }
}