package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class VerusHopSpeedMode extends SpeedMode {
   private float speed = 0.0F;

   public VerusHopSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.speed = 0.0F;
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
            this.speed = RefSpeedUtil.hasSpeedPotion() && RefSpeedUtil.moveSpeedAmplifier() >= 1 ? 0.46F : 0.34F;
            mc.thePlayer.jump();
         } else {
            this.speed *= 0.98F;
         }
         RefSpeedUtil.strafe((double)this.speed);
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