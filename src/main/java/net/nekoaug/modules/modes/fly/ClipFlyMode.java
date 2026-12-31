package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventPacket;
import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.TimeHelper;
import net.minecraft.network.play.client.C03PacketPlayer;

public class ClipFlyMode extends SimpleFlyMode {
   private final TimeHelper timer = new TimeHelper();
   private boolean lastClip = false;

   public ClipFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.timer.reset();
      this.lastClip = false;
   }

   @Override
   public void onPostMotion() {
      if (mc.thePlayer == null) {
         return;
      }
      mc.getTimer().timerSpeed = (float)this.fly.clipTimer.getValue();
      mc.thePlayer.motionX = this.fly.clipMotionX.getValue();
      mc.thePlayer.motionY = this.fly.clipMotionY.getValue();
      mc.thePlayer.motionZ = this.fly.clipMotionZ.getValue();

      if (this.timer.reached2((long)this.fly.clipDelay.getValue())) {
         double yaw = Math.toRadians((double)mc.thePlayer.rotationYaw);
         double x = this.fly.clipX.getValue();
         double y = this.fly.clipY.getValue();
         double z = this.fly.clipZ.getValue();
         mc.thePlayer.setPosition(
            mc.thePlayer.posX + -Math.sin(yaw) * x,
            mc.thePlayer.posY + y,
            mc.thePlayer.posZ + Math.cos(yaw) * z
         );
         this.timer.reset();
         this.lastClip = true;
      }
      mc.thePlayer.jumpMovementFactor = 0.0F;
   }

   @Override
   public void onSendPacket(EventPacket event) {
      if (!(event.getPacket() instanceof C03PacketPlayer)) {
         return;
      }
      C03PacketPlayer packet = (C03PacketPlayer)event.getPacket();
      if (this.fly.clipSpoofGround.getValue()) {
         packet.onGround = true;
      }
      if (this.fly.clipGroundWhenClip.getValue()
         && (this.timer.reached2((long)this.fly.clipDelay.getValue()) || this.lastClip)) {
         packet.onGround = true;
         this.lastClip = false;
      }
   }
}