package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class UNCPHopNewSpeedMode extends SpeedMode {
   private static final double SPEED_VALUE = 0.199999999;
   private static final double BOOST_MULTIPLIER = 0.00718;
   private static final float DAMAGE_BOOST_SPEED = 0.5F;
   private int airTick = 0;

   public UNCPHopNewSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.airTick = 0;
   }

   @Override
   public void onPreUpdate() {
      if (mc.thePlayer == null) {
         return;
      }
      if (mc.thePlayer.fallDistance > 2.0F) {
         if (mc.getTimer().timerSpeed > 1.0F) {
            mc.getTimer().timerSpeed = 1.0F;
         }
         return;
      }
      if (!RefSpeedUtil.moving() || RefSpeedUtil.isInLiquid() || mc.thePlayer.isInWeb || mc.thePlayer.isOnLadder()) {
         return;
      }
      if (mc.thePlayer.onGround) {
         mc.thePlayer.motionY = 0.4;
         this.airTick = 0;
         return;
      }
      if (mc.thePlayer.hurtTime <= 1) {
         this.airTick++;
         if (this.airTick == 5) {
            RefSpeedUtil.strafe();
            mc.thePlayer.motionY = -0.1523351824467155;
         }
      }
      if (mc.thePlayer.hurtTime >= 2 && mc.thePlayer.hurtTime <= 4 && mc.thePlayer.motionY >= 0.0) {
         mc.thePlayer.motionY -= 0.1;
      }
      if (mc.thePlayer.onGround) {
         RefSpeedUtil.strafe((double)Math.max((float)RefSpeedUtil.horizontalSpeed(), (float)this.calculateSpeed(0.281)));
      } else {
         RefSpeedUtil.strafe(
            (double)Math.max((float)RefSpeedUtil.horizontalSpeed(), (float)this.calculateSpeed(0.2)), 0.7F
         );
      }
      if (mc.thePlayer.hurtTime <= 1) {
         switch (mc.thePlayer.ticksExisted % 5) {
            case 0:
               mc.getTimer().timerSpeed = 1.025F;
               break;
            case 2:
               mc.getTimer().timerSpeed = 1.08F;
               break;
            case 4:
               mc.getTimer().timerSpeed = 1.0F;
         }
      } else if (mc.thePlayer.hurtTime > 1) {
         mc.getTimer().timerSpeed = 1.0F;
      }
      mc.thePlayer.motionX *= 1.0 + BOOST_MULTIPLIER;
      mc.thePlayer.motionZ *= 1.0 + BOOST_MULTIPLIER;
      if (mc.thePlayer.hurtTime >= 1) {
         RefSpeedUtil.strafe((double)Math.max((float)RefSpeedUtil.horizontalSpeed(), 0.5F));
      }
   }

   private double calculateSpeed(double baseValue) {
      int amplifier = RefSpeedUtil.moveSpeedAmplifier();
      return baseValue + SPEED_VALUE * (double)amplifier;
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