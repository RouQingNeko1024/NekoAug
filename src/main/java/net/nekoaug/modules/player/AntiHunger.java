package net.nekoaug.modules.player;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.listeners.MotionListener;
import net.nekoaug.events.EventMotion;

public class AntiHunger extends Module implements MotionListener {

   public AntiHunger() {
       super("AntiHunger", "GegenHunger", new Color(66, 135, 245), Categorys.PLAYER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)18);
   }

   @Override
   public void onMotion(EventMotion event) {
      event.setOnGround(false);
   }
}
