package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;
import net.minecraft.network.play.client.C03PacketPlayer;

public class Aac316FlyMode extends SimpleFlyMode {
   private int tick;
   private boolean noFlag;

   public Aac316FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      mc.thePlayer.capabilities.isFlying = true;

      if (this.tick == 2) {
         mc.thePlayer.motionY += 0.05;
      } else if (this.tick > 2) {
         mc.thePlayer.motionY -= 0.05;
         this.tick = 0;
      }

      this.tick++;

      if (!this.noFlag) {
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, mc.thePlayer.onGround));
      }

      if (mc.thePlayer.posY <= 0.0) {
         this.noFlag = true;
      }
   }

   @Override
   public void onDisable() {
      this.noFlag = false;
   }
}