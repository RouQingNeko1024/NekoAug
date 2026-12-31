package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.MoveUtil;
import net.minecraft.network.play.client.C03PacketPlayer;

public class Spartan2FlyMode extends SimpleFlyMode {
   public Spartan2FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      MoveUtil.strafe(0.264F);
      if (mc.thePlayer.ticksExisted % 8 == 0) {
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + 10.0, mc.thePlayer.posZ, true));
      }
   }
}