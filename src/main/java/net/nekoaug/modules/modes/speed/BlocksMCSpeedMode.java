package net.nekoaug.modules.modes.speed;

import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class BlocksMCSpeedMode extends SpeedMode {
   private boolean wasSlow = false;

   public BlocksMCSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      if (mc.thePlayer != null) {
         mc.thePlayer.jumpMovementFactor = 0.02F;
      }
   }

   @Override
   public void onPreUpdate() {
      if (mc.thePlayer == null) {
         return;
      }
      if (mc.thePlayer.ticksExisted % 20 <= 9) {
         mc.getTimer().timerSpeed = 1.05F;
      } else {
         mc.getTimer().timerSpeed = 0.98F;
      }

      PotionEffect effect = mc.thePlayer.getActivePotionEffect(Potion.moveSpeed);
      int amplifier = effect == null ? 0 : effect.getAmplifier();

      if (RefSpeedUtil.moving()) {
         if (mc.thePlayer.onGround) {
            mc.getTimer().timerSpeed = 1.2F;
            this.wasSlow = false;
            mc.thePlayer.jump();
            RefSpeedUtil.strafe(RefSpeedUtil.horizontalSpeed());
            if (mc.thePlayer.isPotionActive(Potion.moveSpeed)) {
               RefSpeedUtil.strafe(RefSpeedUtil.horizontalSpeed() * (double)(1.0F + 0.15F * (float)(amplifier + 1)));
            }
         }
         RefSpeedUtil.strafe(RefSpeedUtil.horizontalSpeed() * (double)(1.06F + 0.1F * (float)(amplifier + 1)));
         if (RefSpeedUtil.horizontalSpeed() < (double)(0.277F + 0.015F * (float)(amplifier + 1))) {
            this.wasSlow = true;
         }
         if (this.wasSlow) {
            RefSpeedUtil.strafe((double)(0.277F + 0.015F * (float)(amplifier + 1)));
         }
      } else {
         mc.thePlayer.motionX = 0.0;
         mc.thePlayer.motionZ = 0.0;
         this.wasSlow = true;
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