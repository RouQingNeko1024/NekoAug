package net.nekoaug.cosmetics.render;

import net.nekoaug.cosmetics.MoreCosmeticsCore;
import net.nekoaug.cosmetics.model.CosmeticModelLoader;
import java.util.HashMap;

public abstract class AbstractCosmeticRenderer {
   public CosmeticModelLoader modelLoader;
   public HashMap playerRenderLayers;

   public AbstractCosmeticRenderer() {
       super();
      this.modelLoader = MoreCosmeticsCore.getInstance().getModelLoader();
      this.playerRenderLayers = new HashMap();
   }

   public abstract void registerRenderLayers();



}
