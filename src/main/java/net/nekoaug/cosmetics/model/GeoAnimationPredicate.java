package net.nekoaug.cosmetics.model;

@FunctionalInterface
public interface GeoAnimationPredicate {
   GeoPlayState test(GeoAnimationEvent geoAnimationEvent);
}
