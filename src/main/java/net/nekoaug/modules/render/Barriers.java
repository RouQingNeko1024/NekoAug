package net.nekoaug.modules.render;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;

public class Barriers extends Module {

   public Barriers() {
       super("Barriers", "Barrieren", new Color(93, 98, 227), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
      mc.renderGlobal.loadRenderers();
   }

   @Override
   public void onDisable() {
      mc.renderGlobal.loadRenderers();
   }

   @Override
   public void updateEventSubscriptions() {
   }
}
