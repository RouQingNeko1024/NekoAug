package net.nekoaug.modules.modes.speed;

import net.minecraft.potion.Potion;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class BlocksMCHopSpeedMode extends SpeedMode {
   public BlocksMCHopSpeedMode(String str, Speed speed2) {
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
      if (mc.thePlayer.isInWater() || mc.thePlayer.isInLava() || mc.thePlayer.isInWeb || mc.thePlayer.isOnLadder()) {
         return;
      }
      if (!RefSpeedUtil.moving()) {
         return;
      }
      if (mc.thePlayer.onGround) {
         mc.thePlayer.jump();
         return;
      }

      RefSpeedUtil.strafe((double)((float)RefSpeedUtil.horizontalSpeed() - 0.004F));

      if (mc.thePlayer.getActivePotionEffect(Potion.moveSpeed) != null
         && mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier() > 0
         && mc.thePlayer.airTicks == 3) {
         mc.thePlayer.motionX *= 1.12;
         mc.thePlayer.motionZ *= 1.12;
      }

      if (mc.thePlayer.airTicks == 4 && mc.thePlayer.posY % 1.0 == 0.16610926093821377) {
         mc.thePlayer.motionY = -0.09800000190734863;
      }

      if (mc.thePlayer.hurtTime == 9) {
         RefSpeedUtil.strafe(Math.max(RefSpeedUtil.horizontalSpeed(), 0.7));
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