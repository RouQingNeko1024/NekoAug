package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.utils.TimeHelper;

public class TeleportCubeCraftSpeedMode extends SpeedMode {
   private final TimeHelper timer = new TimeHelper();
   private static final double PORT_LENGTH = 1.0;

   public TeleportCubeCraftSpeedMode(String str, Speed speed2) {
      super(str, speed2);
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
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
      if (mc.thePlayer == null) {
         return;
      }
      if (RefSpeedUtil.moving() && mc.thePlayer.onGround && this.timer.reached2(300L)) {
         double yaw = MoveUtil.getDirection();
         event.setX(-Math.sin(yaw) * PORT_LENGTH);
         event.setZ(Math.cos(yaw) * PORT_LENGTH);
         this.timer.reset();
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}