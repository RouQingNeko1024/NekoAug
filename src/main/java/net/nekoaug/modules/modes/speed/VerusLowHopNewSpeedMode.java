package net.nekoaug.modules.modes.speed;

import net.minecraft.potion.Potion;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class VerusLowHopNewSpeedMode extends SpeedMode {
   private float speedValue = 0.0F;

   public VerusLowHopNewSpeedMode(String str, Speed speed2) {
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
            mc.thePlayer.jump();
            if (mc.thePlayer.isPotionActive(Potion.moveSpeed)) {
               int amplifier = mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier();
               if (amplifier == 1) {
                  this.speedValue = 0.55F;
               } else if (amplifier >= 2) {
                  this.speedValue = 0.7F;
               } else {
                  this.speedValue = 0.33F;
               }
            }

            this.speedValue = mc.thePlayer.isPotionActive(Potion.moveSlowdown)
                  && mc.thePlayer.getActivePotionEffect(Potion.moveSlowdown).getAmplifier() == 1
               ? 0.3F
               : 0.33F;
         } else {
            if (mc.thePlayer.airTicks <= 1) {
               mc.thePlayer.motionY = -0.09800000190734863;
            }

            this.speedValue *= 0.99F;
         }

         RefSpeedUtil.strafe((double)this.speedValue);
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
