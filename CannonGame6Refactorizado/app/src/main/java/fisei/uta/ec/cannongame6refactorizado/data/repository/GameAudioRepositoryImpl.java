package fisei.uta.ec.cannongame6refactorizado.data.repository;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.util.SparseIntArray;

import fisei.uta.ec.cannongame6refactorizado.R;
import fisei.uta.ec.cannongame6refactorizado.domain.repository.GameAudioRepository;

public class GameAudioRepositoryImpl implements GameAudioRepository {
    public static final int TARGET_SOUND_ID = 0;
    public static final int CANNON_SOUND_ID = 1;
    public static final int BLOCKER_SOUND_ID = 2;

    private SoundPool soundPool;
    private final SparseIntArray soundMap;

    public GameAudioRepositoryImpl(Context context) {
        AudioAttributes attrBuilder = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(1)
                .setAudioAttributes(attrBuilder)
                .build();

        soundMap = new SparseIntArray(3);
        soundMap.put(TARGET_SOUND_ID, soundPool.load(context, R.raw.target_hit, 1));
        soundMap.put(CANNON_SOUND_ID, soundPool.load(context, R.raw.cannon_fire, 1));
        soundMap.put(BLOCKER_SOUND_ID, soundPool.load(context, R.raw.blocker_hit, 1));
    }

    @Override
    public void playSound(int soundId) {
        if (soundPool != null) {
            soundPool.play(soundMap.get(soundId), 1.0f, 1.0f, 1, 0, 1.0f);
        }
    }

    @Override
    public void release() {
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
    }
}