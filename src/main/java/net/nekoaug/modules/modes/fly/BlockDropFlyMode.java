package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventPacket;
import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.MoveUtil;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;

public class BlockDropFlyMode extends SimpleFlyMode {
   private double startX;
   private double startY;
   private double startZ;
   private float startYaw;
   private float startPitch;

   public BlockDropFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      if (mc.thePlayer == null) {
         return;
      }
      this.startX = mc.thePlayer.posX;
      this.startY = mc.thePlayer.posY;
      this.startZ = mc.thePlayer.posZ;
      this.startYaw = mc.thePlayer.rotationYaw;
      this.startPitch = mc.thePlayer.rotationPitch;
   }

   @Override
   public void onUpdate() {
      if (mc.thePlayer == null) {
         return;
      }

      mc.thePlayer.motionX = 0.0;
      mc.thePlayer.motionY = 0.0;
      mc.thePlayer.motionZ = 0.0;

      if (mc.gameSettings.keyBindJump.isKeyDown()) {
         mc.thePlayer.motionY = this.fly.blockDropVerticalSpeed.getValue();
      }
      if (mc.gameSettings.keyBindSneak.isKeyDown()) {
         mc.thePlayer.motionY -= this.fly.blockDropVerticalSpeed.getValue();
      }

      MoveUtil.strafe((float)(this.fly.blockDropHorizontalSpeed.getValue()));

      for (int i = 0; i < 2; i++) {
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C06PacketPlayerPosLook(this.startX, this.startY, this.startZ, this.startYaw, this.startPitch, true));
      }
      for (int i = 0; i < 2; i++) {
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C06PacketPlayerPosLook(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, this.startYaw, this.startPitch, false));
      }
   }

   @Override
   public void onSendPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer) {
         event.cancel();
      }
   }

   @Override
   public void onReadPacket(EventPacket event) {
      if (event.getPacket() instanceof S08PacketPlayerPosLook) {
         S08PacketPlayerPosLook packet = (S08PacketPlayerPosLook)event.getPacket();
         this.startX = packet.getX();
         this.startY = packet.getY();
         this.startZ = packet.getZ();
         this.startYaw = packet.getYaw();
         this.startPitch = packet.getPitch();
         event.cancel();
      }
   }
}