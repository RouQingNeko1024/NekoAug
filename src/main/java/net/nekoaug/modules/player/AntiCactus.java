package net.nekoaug.modules.player;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.BooleanValue;

public class AntiCactus extends Module {
   public final BooleanValue onlySide;

   public AntiCactus() {
       super("AntiCactus", "Gegenkaktus", new Color(222, 129, 71), Categorys.PLAYER);
      this.onlySide = new BooleanValue(this, "OnlySide", true);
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
