package net.nekoaug.cosmetics.model;


import net.nekoaug.cosmetics.CosmeticTickListener;
public class GeoAnimationTickListener implements CosmeticTickListener {
   private final GeoAnimationData animationData;

   public GeoAnimationTickListener(GeoAnimationData geoAnimationData) {
      this.animationData = geoAnimationData;
   }

   @Override
   public void onTick(int n) {
      this.animationData.tick++;
   }
}
