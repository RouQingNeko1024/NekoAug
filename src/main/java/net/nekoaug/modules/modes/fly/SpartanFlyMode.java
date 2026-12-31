package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;
import net.minecraft.network.play.client.C03PacketPlayer;

public class SpartanFlyMode extends SimpleFlyMode {
   private int timer = 0;

   public SpartanFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.timer = 0;
   }

   @Override
   public void onUpdate() {
      mc.thePlayer.motionY = 0.0;
      this.timer++;
      if (this.timer >= 12) {
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + 8.0, mc.thePlayer.posZ, true));
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY - 8.0, mc.thePlayer.posZ, true));
         this.timer = 0;
      }
   }
}