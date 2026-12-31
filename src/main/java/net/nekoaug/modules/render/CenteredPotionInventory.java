package net.nekoaug.modules.render;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;

public class CenteredPotionInventory extends Module {

   public CenteredPotionInventory() {
       super("CenteredPotionInventory", "ZentralesGetränkeInventar", new Color(77, 90, 112), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
   }
}
