package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.utils.TimeHelper;
import net.minecraft.network.play.client.C03PacketPlayer;

public class MineSecureFlyMode extends SimpleFlyMode {
   private final TimeHelper timer = new TimeHelper();

   public MineSecureFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      mc.thePlayer.capabilities.isFlying = false;
      mc.thePlayer.motionY = mc.gameSettings.keyBindSneak.isKeyDown() ? 0.0 : -0.01;
      MoveUtil.setSpeed((float)this.fly.vanillaSpeed.getValue(), true);
      if (!this.timer.reached2(150L) || !mc.gameSettings.keyBindJump.isKeyDown()) {
         return;
      }
      double x = mc.thePlayer.posX;
      double y = mc.thePlayer.posY;
      double z = mc.thePlayer.posZ;
      mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y + 5.0, z, false));
      mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(0.5, -1000.0, 0.5, false));
      double yaw = Math.toRadians((double)mc.thePlayer.rotationYaw);
      mc.thePlayer.setPosition(x - Math.sin(yaw) * 0.4, y, z + Math.cos(yaw) * 0.4);
      this.timer.reset();
   }
}