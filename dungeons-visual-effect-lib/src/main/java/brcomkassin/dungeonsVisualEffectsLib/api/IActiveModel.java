package brcomkassin.dungeonsVisualEffectsLib.api;

public interface IActiveModel {
    void playAnimation(String animationId, double speed, boolean looping);
    void setScale(double scale);
}