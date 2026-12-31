package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.MoveUtil;
import net.minecraft.network.play.client.C03PacketPlayer;

public class OldNcpFlyMode extends SimpleFlyMode {
   public OldNcpFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      if (!mc.thePlayer.onGround) {
         return;
      }

      double x = mc.thePlayer.posX;
      double y = mc.thePlayer.posY;
      double z = mc.thePlayer.posZ;

      for (int i = 0; i < 4; i++) {
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y + 1.01, z, false));
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y, z, false));
      }

      mc.thePlayer.jump();
      mc.thePlayer.swingItem();
   }

   @Override
   public void onUpdate() {
      if (this.startY > mc.thePlayer.posY) {
         mc.thePlayer.motionY = -1.0E-33;
      }
      if (mc.gameSettings.keyBindSneak.isKeyDown()) {
         mc.thePlayer.motionY = -0.2;
      }
      if (mc.gameSettings.keyBindJump.isKeyDown() && mc.thePlayer.posY < this.startY - 0.1) {
         mc.thePlayer.motionY = 0.2;
      }
      MoveUtil.strafe();
   }
}