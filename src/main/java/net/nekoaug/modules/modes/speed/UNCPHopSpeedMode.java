package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class UNCPHopSpeedMode extends SpeedMode {
   private float speed = 0.0F;
   private int tick = 0;

   public UNCPHopSpeedMode(String str, Speed speed2) {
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
      if (mc.thePlayer == null) {
         return;
      }
      if (RefSpeedUtil.isInLiquid() || mc.thePlayer.isInWeb || mc.thePlayer.isOnLadder()) {
         return;
      }
      if (RefSpeedUtil.moving()) {
         if (mc.thePlayer.onGround) {
            this.speed = RefSpeedUtil.hasSpeedPotion() && RefSpeedUtil.moveSpeedAmplifier() >= 1 ? 0.4563F : 0.3385F;
            mc.thePlayer.jump();
         } else {
            this.speed *= 0.98F;
         }
         if (!mc.thePlayer.onGround && mc.thePlayer.fallDistance > 2.0F) {
            mc.getTimer().timerSpeed = 1.0F;
            return;
         }
         RefSpeedUtil.strafe((double)this.speed);
         if (!mc.thePlayer.onGround && ++this.tick % 3 == 0) {
            mc.getTimer().timerSpeed = 1.0815F;
            this.tick = 0;
         } else {
            mc.getTimer().timerSpeed = 0.9598F;
         }
      } else {
         mc.getTimer().timerSpeed = 1.0F;
      }
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}