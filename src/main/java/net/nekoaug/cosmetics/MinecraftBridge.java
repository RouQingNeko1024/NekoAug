package net.nekoaug.cosmetics;

import net.nekoaug.cosmetics.model.CosmeticModelLoader;
import net.nekoaug.cosmetics.render.AbstractCosmeticRenderer;
import java.util.UUID;

public interface MinecraftBridge extends CosmeticTickListener {
   void bindTexture(int n);

   String getUsername(long l);

   boolean joinServer(long l, String str);

   int getScrollDelta();

   boolean isKeyDown(int n);

   UUID getPlayerUuid(boolean flag);

   AbstractCosmeticRenderer createCosmeticRenderer();

   CosmeticModelLoader createModelLoader();
}
