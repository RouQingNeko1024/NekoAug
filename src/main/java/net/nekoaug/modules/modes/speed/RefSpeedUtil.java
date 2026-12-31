package net.nekoaug.modules.modes.speed;

import java.math.BigDecimal;
import java.math.RoundingMode;
import net.minecraft.potion.Potion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.utils.interfaces.MC;

public final class RefSpeedUtil implements MC {
   private RefSpeedUtil() {
   }

   public static double baseSpeed() {
      return MoveUtil.getBaseMoveSpeed();
   }

   public static void strafe() {
      MoveUtil.strafe(MoveUtil.getSpeed(), 1.0F);
   }

   public static void strafe(double speed) {
      MoveUtil.strafe(speed, 1.0F);
   }

   public static void strafe(double speed, float strength) {
      MoveUtil.strafe(speed, strength);
   }

   public static double horizontalSpeed() {
      return MoveUtil.getSpeed();
   }

   public static boolean moving() {
      return MoveUtil.isMoving();
   }

   public static boolean isInLiquid() {
      return mc.thePlayer.isInWater() || mc.thePlayer.isInLava();
   }

   public static int moveSpeedAmplifier() {
      return mc.thePlayer.isPotionActive(Potion.moveSpeed)
         ? mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier() : 0;
   }

   public static boolean hasSpeedPotion() {
      return mc.thePlayer.isPotionActive(Potion.moveSpeed);
   }

   public static double roundedBHopValue(double value) {
      return new BigDecimal(value).setScale(3, RoundingMode.HALF_UP).doubleValue();
   }

   public static int updateBHopTimer(int timerDelay) {
      int next = (timerDelay + 1) % 5;
      if (next != 0) {
         mc.getTimer().timerSpeed = 1.0F;
         return next;
      }
      if (moving()) {
         mc.getTimer().timerSpeed = 32767.0F;
         mc.getTimer().timerSpeed = 1.3F;
         mc.thePlayer.motionX *= 1.0199999809265137;
         mc.thePlayer.motionZ *= 1.0199999809265137;
      }
      return 0;
   }

   public static void applyBHopDirection(
      EventMoveEntity event, double moveSpeed, float movementForward, float movementStrafe, float yaw
   ) {
      float forward = movementForward;
      float strafe = movementStrafe;
      float rotationYaw = yaw;
      if (forward == 0.0F && strafe == 0.0F) {
         event.setX(0.0);
         event.setZ(0.0);
         return;
      }
      if (forward != 0.0F) {
         if (strafe >= 1.0F) {
            rotationYaw += forward > 0.0F ? -45.0F : 45.0F;
            strafe = 0.0F;
         } else if (strafe <= -1.0F) {
            rotationYaw += forward > 0.0F ? 45.0F : -45.0F;
            strafe = 0.0F;
         }
         if (forward > 0.0F) {
            forward = 1.0F;
         } else if (forward < 0.0F) {
            forward = -1.0F;
         }
      }
      double radians = Math.toRadians((double)(rotationYaw + 90.0F));
      double cosine = Math.cos(radians);
      double sine = Math.sin(radians);
      event.setX((double)forward * moveSpeed * cosine + (double)strafe * moveSpeed * sine);
      event.setZ((double)forward * moveSpeed * sine - (double)strafe * moveSpeed * cosine);
   }
}