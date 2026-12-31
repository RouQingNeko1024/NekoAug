package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.modules.movement.Fly;

public abstract class SimpleFlyMode extends FlyMode {
   public SimpleFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void onPreUpdate() {
   }

   public void onMotion(EventMotion event) {
   }

   public void onMoveEntity(EventMoveEntity event) {
   }
}
