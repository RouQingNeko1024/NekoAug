package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.MoveUtil;
import net.minecraft.network.play.client.C00PacketKeepAlive;

public class KeepAliveFlyMode extends SimpleFlyMode {
   public KeepAliveFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C00PacketKeepAlive());
      mc.thePlayer.capabilities.isFlying = false;
      double vertical = this.fly.vanillaSpeedVertical.getValue();
      if (mc.gameSettings.keyBindJump.isKeyDown()) {
         mc.thePlayer.motionY = vertical;
      } else if (mc.gameSettings.keyBindSneak.isKeyDown()) {
         mc.thePlayer.motionY = -vertical;
      } else {
         mc.thePlayer.motionY = 0.0;
      }
      MoveUtil.setSpeed((float)this.fly.vanillaSpeed.getValue(), true);
   }
}