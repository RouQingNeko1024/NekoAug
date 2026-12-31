package net.nekoaug.cosmetics.model;

@FunctionalInterface
public interface SoundKeyframeListener {
   void playSound(SoundKeyframeEvent soundKeyframeEvent);
}
