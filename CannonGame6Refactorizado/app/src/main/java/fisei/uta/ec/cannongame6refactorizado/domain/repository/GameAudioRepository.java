package fisei.uta.ec.cannongame6refactorizado.domain.repository;

public interface GameAudioRepository {
    void playSound(int soundId);
    void release();
}