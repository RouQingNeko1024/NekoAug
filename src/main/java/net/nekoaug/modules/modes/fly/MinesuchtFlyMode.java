package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.util.Vec3;

public class MinesuchtFlyMode extends SimpleFlyMode {
   private long minesuchtTP = 0L;

   public MinesuchtFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      double x = mc.thePlayer.posX;
      double y = mc.thePlayer.posY;
      double z = mc.thePlayer.posZ;
      if (!mc.gameSettings.keyBindForward.isKeyDown()) {
         return;
      }

      if (System.currentTimeMillis() - this.minesuchtTP > 99L) {
         Vec3 vec = mc.thePlayer.getPositionEyes(1.0F).add(mc.thePlayer.getLook(1.0F).scale(7.0));
         if (mc.thePlayer.fallDistance > 0.8F) {
            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y + 50.0, z, false));
            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y + 20.0, z, true));
            mc.thePlayer.fall(100.0F, 100.0F);
            mc.thePlayer.fallDistance = 0.0F;
         }

         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(vec.xCoord, y + 50.0, vec.zCoord, true));
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y, z, false));
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(vec.xCoord, y, vec.zCoord, true));
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y, z, false));
         this.minesuchtTP = System.currentTimeMillis();
      } else {
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y, z, false));
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y, z, true));
      }
   }
}