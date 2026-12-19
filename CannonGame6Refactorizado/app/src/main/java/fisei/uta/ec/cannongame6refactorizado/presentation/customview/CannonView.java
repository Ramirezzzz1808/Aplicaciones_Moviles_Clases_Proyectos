package fisei.uta.ec.cannongame6refactorizado.presentation.customview;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import androidx.annotation.NonNull;

import fisei.uta.ec.cannongame6refactorizado.R;
import fisei.uta.ec.cannongame6refactorizado.domain.model.Blocker;
import fisei.uta.ec.cannongame6refactorizado.domain.model.Cannon;
import fisei.uta.ec.cannongame6refactorizado.domain.model.Cannonball;
import fisei.uta.ec.cannongame6refactorizado.domain.model.Target;
import fisei.uta.ec.cannongame6refactorizado.presentation.viewmodel.CannonGameViewModel;

public class CannonView extends SurfaceView implements SurfaceHolder.Callback {

    private CannonThread cannonThread;
    private CannonGameViewModel viewModel;

    private final Paint textPaint;
    private final Paint backgroundPaint;
    private final Paint elementPaint;

    public CannonView(Context context, AttributeSet attrs) {
        super(context, attrs);
        getHolder().addCallback(this);

        textPaint = new Paint();
        textPaint.setAntiAlias(true);

        backgroundPaint = new Paint();
        backgroundPaint.setColor(Color.WHITE);

        elementPaint = new Paint();
        elementPaint.setAntiAlias(true);
    }

    public void setViewModel(CannonGameViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (viewModel != null && w > 0 && h > 0) {
            viewModel.setScreenDimensions(w, h);
            textPaint.setTextSize((float) (h * (1.0 / 18.0)));

            // Si el juego no ha iniciado o terminó, creamos un nuevo juego con dimensiones reales
            if (viewModel.getCannon() == null || viewModel.isGameOver()) {
                viewModel.newGame();
            } else {
                // Si el juego ya está activo, re-alineamos el cañón en posición neutra horizontal
                viewModel.alignCannon(w, h / 2f);
            }
        }
    }

    public void startThread() {
        if (cannonThread == null || !cannonThread.isAlive()) {
            cannonThread = new CannonThread(getHolder());
            cannonThread.setRunning(true);
            cannonThread.start();
        }
    }

    public void stopGame() {
        if (cannonThread != null) {
            cannonThread.setRunning(false);
        }
    }

    public void drawGameElements(Canvas canvas) {
        if (viewModel == null || canvas == null) return;

        canvas.drawRect(0, 0, canvas.getWidth(), canvas.getHeight(), backgroundPaint);

        canvas.drawText(getResources().getString(
                R.string.time_remaining_format, viewModel.getTimeLeft()), 50, textPaint.getTextSize() + 20, textPaint);

        Cannon cannon = viewModel.getCannon();
        if (cannon != null) {
            elementPaint.setColor(Color.BLACK);
            elementPaint.setStrokeWidth(cannon.getBarrelWidth());
            canvas.drawLine(0, getHeight() / 2f, cannon.getBarrelEndX(), cannon.getBarrelEndY(), elementPaint);
            canvas.drawCircle(0, getHeight() / 2f, cannon.getBaseRadius(), elementPaint);

            Cannonball ball = cannon.getCannonball();
            if (ball != null && ball.isOnScreen()) {
                elementPaint.setColor(ball.getColor());
                canvas.drawCircle(ball.getX() + ball.getRadius(),
                        ball.getY() + ball.getRadius(), ball.getRadius(), elementPaint);
            }
        }

        Blocker blocker = viewModel.getBlocker();
        if (blocker != null) {
            elementPaint.setColor(blocker.getColor());
            canvas.drawRect(blocker.getX(), blocker.getY(),
                    blocker.getX() + blocker.getWidth(),
                    blocker.getY() + blocker.getLength(), elementPaint);
        }

        if (viewModel.getTargets() != null) {
            for (Target target : viewModel.getTargets()) {
                elementPaint.setColor(target.getColor());
                canvas.drawRect(target.getX(), target.getY(),
                        target.getX() + target.getWidth(),
                        target.getY() + target.getLength(), elementPaint);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int action = e.getAction();
        if ((action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) && viewModel != null) {
            viewModel.alignAndFireCannonball(e.getX(), e.getY());
        }
        return true;
    }

    @Override
    public void surfaceCreated(@NonNull SurfaceHolder holder) {
        if (viewModel != null && !viewModel.isGameOver()) {
            startThread();
        }
    }

    @Override
    public void surfaceChanged(@NonNull SurfaceHolder holder, int format, int width, int height) {}

    @Override
    public void surfaceDestroyed(@NonNull SurfaceHolder holder) {
        stopGame();
    }

    private class CannonThread extends Thread {
        private final SurfaceHolder surfaceHolder;
        private boolean threadIsRunning = true;

        public CannonThread(SurfaceHolder holder) {
            surfaceHolder = holder;
            setName("CannonThread");
        }

        public void setRunning(boolean running) {
            threadIsRunning = running;
        }

        @Override
        public void run() {
            Canvas canvas = null;
            long previousFrameTime = System.currentTimeMillis();

            while (threadIsRunning) {
                try {
                    canvas = surfaceHolder.lockCanvas(null);
                    synchronized (surfaceHolder) {
                        if (canvas != null && viewModel != null && !viewModel.isGameOver()) {
                            long currentTime = System.currentTimeMillis();
                            double elapsedTimeMS = currentTime - previousFrameTime;
                            viewModel.updatePositions(elapsedTimeMS);
                            viewModel.testForCollisions();
                            drawGameElements(canvas);
                            previousFrameTime = currentTime;
                        }
                    }
                } finally {
                    if (canvas != null) {
                        surfaceHolder.unlockCanvasAndPost(canvas);
                    }
                }
            }
        }
    }
}