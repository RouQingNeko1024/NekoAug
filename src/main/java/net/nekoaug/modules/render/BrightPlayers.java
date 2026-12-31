package net.nekoaug.modules.render;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;

public class BrightPlayers extends Module {

   public BrightPlayers() {
       super("BrightPlayers", "HelleSpieler", new Color(175, 187, 250), Categorys.RENDER);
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
