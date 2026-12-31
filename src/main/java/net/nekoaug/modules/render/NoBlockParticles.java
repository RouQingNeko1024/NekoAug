package net.nekoaug.modules.render;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;

public class NoBlockParticles extends Module {

   public NoBlockParticles() {
       super("NoBlockParticles", "KeineBlockBrechEffekte", new Color(219, 181, 75), Categorys.RENDER);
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
