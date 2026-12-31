package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.MoveUtil;
import net.minecraft.network.play.client.C03PacketPlayer;

public class Aac1910FlyMode extends SimpleFlyMode {
   private double jump;

   public Aac1910FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.jump = 3.8;
   }

   @Override
   public void onUpdate() {
      if (mc.gameSettings.keyBindJump.isKeyDown()) {
         this.jump += 0.2;
      }
      if (mc.gameSettings.keyBindSneak.isKeyDown()) {
         this.jump -= 0.2;
      }

      if (this.startY + this.jump > mc.thePlayer.posY) {
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer(true));
         mc.thePlayer.motionY = 0.8;
         MoveUtil.strafe((float)(this.fly.aacSpeed.getValue()));
      }

      MoveUtil.strafe();
   }
}