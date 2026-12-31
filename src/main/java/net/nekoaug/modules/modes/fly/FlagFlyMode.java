package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;
import net.minecraft.network.play.client.C03PacketPlayer;

public class FlagFlyMode extends SimpleFlyMode {
   public FlagFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      double x = mc.thePlayer.posX;
      double y = mc.thePlayer.posY;
      double z = mc.thePlayer.posZ;
      double yOffset = (mc.gameSettings.keyBindJump.isKeyDown() ? 1.5624 : 1.0E-8) - (mc.gameSettings.keyBindSneak.isKeyDown() ? 0.0624 : 2.0E-8);
      mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x + mc.thePlayer.motionX * 999.0, y + yOffset, z + mc.thePlayer.motionZ * 999.0, true));
      mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x + mc.thePlayer.motionX * 999.0, y - 6969.0, z + mc.thePlayer.motionZ * 999.0, true));
      mc.thePlayer.setPosition(x + mc.thePlayer.motionX * 11.0, y, z + mc.thePlayer.motionZ * 11.0);
      mc.thePlayer.motionY = 0.0;
   }
}