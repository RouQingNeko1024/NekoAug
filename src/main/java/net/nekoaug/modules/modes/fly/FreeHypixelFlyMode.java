package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventMove;
import net.nekoaug.modules.movement.Fly;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class FreeHypixelFlyMode extends SimpleFlyMode {
   private int timer = 0;
   private float startYaw = 0.0F;
   private float startPitch = 0.0F;

   public FreeHypixelFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.timer = 0;
      mc.thePlayer.setPositionAndUpdate(mc.thePlayer.posX, mc.thePlayer.posY + 0.42, mc.thePlayer.posZ);
      this.startYaw = mc.thePlayer.rotationYaw;
      this.startPitch = mc.thePlayer.rotationPitch;
   }

   @Override
   public void onUpdate() {
      if (this.timer >= 10) {
         mc.thePlayer.capabilities.isFlying = true;
         return;
      }

      mc.thePlayer.rotationYaw = this.startYaw;
      mc.thePlayer.rotationPitch = this.startPitch;
      mc.thePlayer.motionX = 0.0;
      mc.thePlayer.motionZ = 0.0;

      if (this.startY == new BigDecimal(mc.thePlayer.posY).setScale(3, RoundingMode.HALF_DOWN).doubleValue()) {
         this.timer++;
      }
   }

   @Override
   public void onMoveFlying(EventMove event) {
      if (this.timer < 10) {
         mc.thePlayer.motionX = 0.0;
         mc.thePlayer.motionZ = 0.0;
      }
   }
}