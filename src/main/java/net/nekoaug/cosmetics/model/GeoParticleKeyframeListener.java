package net.nekoaug.cosmetics.model;

@FunctionalInterface
public interface GeoParticleKeyframeListener {
   void summonParticle(ParticleKeyframeEvent particleKeyframeEvent);
}
