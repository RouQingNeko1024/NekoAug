package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.modules.movement.Fly;

public class BedwarsPracticeFlyMode extends FlyMode {
   public BedwarsPracticeFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      mc.thePlayer.motionY = 0.0;
      MoveUtil.setSpeed2(0.3F);
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
