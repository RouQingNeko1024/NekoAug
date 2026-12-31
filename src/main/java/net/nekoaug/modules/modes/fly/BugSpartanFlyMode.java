package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.MoveUtil;
import net.minecraft.network.play.client.C03PacketPlayer;

public class BugSpartanFlyMode extends SimpleFlyMode {
   public BugSpartanFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      double x = mc.thePlayer.posX;
      double y = mc.thePlayer.posY;
      double z = mc.thePlayer.posZ;

      for (int i = 0; i < 65; i++) {
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y + 0.049, z, false));
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y, z, false));
      }

      mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y + 0.1, z, true));
      mc.thePlayer.motionX *= 0.1;
      mc.thePlayer.motionZ *= 0.1;
      mc.thePlayer.swingItem();
   }

   @Override
   public void onUpdate() {
      mc.thePlayer.capabilities.isFlying = false;
      double speed = this.fly.vanillaSpeed.getValue();
      if (mc.gameSettings.keyBindJump.isKeyDown()) {
         mc.thePlayer.motionY = speed;
      } else if (mc.gameSettings.keyBindSneak.isKeyDown()) {
         mc.thePlayer.motionY = -speed;
      } else {
         mc.thePlayer.motionY = 0.0;
      }
      MoveUtil.setSpeed((float)speed, true);
   }
}