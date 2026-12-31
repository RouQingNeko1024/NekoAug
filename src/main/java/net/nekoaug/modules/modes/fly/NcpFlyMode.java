package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventPacket;
import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.MoveUtil;
import net.minecraft.network.play.client.C03PacketPlayer;

public class NcpFlyMode extends SimpleFlyMode {
   public NcpFlyMode(String str, Fly fly2) {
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
      mc.thePlayer.motionY = mc.gameSettings.keyBindSneak.isKeyDown() ? -0.5 : -this.fly.ncpMotion.getValue();
      MoveUtil.strafe();
   }

   @Override
   public void onSendPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer) {
         ((C03PacketPlayer)event.getPacket()).onGround = true;
      }
   }
}