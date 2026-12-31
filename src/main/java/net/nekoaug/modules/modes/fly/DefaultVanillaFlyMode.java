package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventMove;
import net.nekoaug.events.EventPacket;
import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.utils.TimeHelper;
import net.minecraft.block.Block;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.util.AxisAlignedBB;

public class DefaultVanillaFlyMode extends SimpleFlyMode {
   private int packets = 0;
   private float kickBypassMotion = 0.0F;
   private final TimeHelper groundTimer = new TimeHelper();

   public DefaultVanillaFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.packets = 0;
      this.kickBypassMotion = 0.0F;
   }

   @Override
   public void onMoveFlying(EventMove event) {
      if (mc.thePlayer.isDead) {
         return;
      }

      if (this.fly.defaultSmooth.getValue()) {
         mc.thePlayer.capabilities.isFlying = true;
         mc.thePlayer.capabilities.setFlySpeed((float)(this.fly.defaultSpeed.getValue() * 0.05));
      } else {
         mc.thePlayer.capabilities.isFlying = false;
         mc.thePlayer.motionX = 0.0;
         mc.thePlayer.motionY = 0.0;
         mc.thePlayer.motionZ = 0.0;
         if (mc.gameSettings.keyBindJump.isKeyDown()) {
            mc.thePlayer.motionY += this.fly.defaultVertical.getValue();
         }
         if (mc.gameSettings.keyBindSneak.isKeyDown()) {
            mc.thePlayer.motionY -= this.fly.defaultVertical.getValue();
         }
         MoveUtil.strafe((float)(this.fly.defaultSpeed.getValue()));
      }

      if (this.fly.defaultNoClip.getValue()) {
         mc.thePlayer.noClip = true;
      }

      if (this.fly.defaultKickBypass.getValue() && this.fly.defaultKickBypassMode.getSelectedValue().equals("Motion")) {
         this.kickBypassMotion = (float)this.fly.defaultKickBypassMotion.getValue();
         if (mc.thePlayer.ticksExisted % 2 == 0) {
            this.kickBypassMotion = -this.kickBypassMotion;
         }
         if (!mc.gameSettings.keyBindJump.isPressed() && !mc.gameSettings.keyBindSneak.isPressed()) {
            mc.thePlayer.motionY = (double)this.kickBypassMotion;
         }
      }

      double ySpeed = 0.0;
      if (mc.gameSettings.keyBindJump.isKeyDown()) {
         ySpeed += this.fly.defaultVertical.getValue();
      }
      if (mc.gameSettings.keyBindSneak.isKeyDown()) {
         ySpeed -= this.fly.defaultVertical.getValue();
      }

      mc.thePlayer.motionY = ySpeed;
      mc.thePlayer.onGround = false;
      mc.thePlayer.isInWeb = false;

      if (this.fly.defaultKickBypass.getValue() && this.fly.defaultKickBypassMode.getSelectedValue().equals("Packet") && this.packets++ >= 40) {
         this.packets = 0;
         this.handleVanillaKickBypass();
      }
   }

   @Override
   public void onSendPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer) {
         C03PacketPlayer packet = (C03PacketPlayer)event.getPacket();
         if (this.fly.defaultSpoofGround.getValue()) {
            packet.onGround = true;
         }
         if (this.packets++ >= 40 && this.fly.defaultKickBypass.getValue() && this.fly.defaultKickBypassMode.getSelectedValue().equals("Packet")) {
            this.packets = 0;
            this.handleVanillaKickBypass();
         }
      }
   }

   private void handleVanillaKickBypass() {
      if (!this.fly.defaultKickBypass.getValue() || !this.groundTimer.reached2(1000L)) {
         return;
      }

      double ground = this.calculateGround() + 0.5;
      double posY = mc.thePlayer.posY;

      while (posY > ground) {
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, posY, mc.thePlayer.posZ, true));
         if (posY - 8.0 < ground) {
            break;
         }
         posY -= 8.0;
      }

      mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, ground, mc.thePlayer.posZ, true));
      posY = ground;

      while (posY < mc.thePlayer.posY) {
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, posY, mc.thePlayer.posZ, true));
         if (posY + 8.0 > mc.thePlayer.posY) {
            break;
         }
         posY += 8.0;
      }

      mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, true));
      this.groundTimer.reset();
   }

   private double calculateGround() {
      AxisAlignedBB playerBox = mc.thePlayer.getEntityBoundingBox();
      double blockHeight = 0.05;
      double ground = mc.thePlayer.posY;

      while (ground > 0.0) {
         AxisAlignedBB customBox = AxisAlignedBB.fromBounds(playerBox.maxX, ground + blockHeight, playerBox.maxZ, playerBox.minX, ground, playerBox.minZ);
         if (mc.theWorld.checkBlockCollision(customBox)) {
            if (blockHeight <= 0.05) {
               return ground + blockHeight;
            }
            ground += blockHeight;
            blockHeight = 0.05;
         }
         ground -= blockHeight;
      }

      return 0.0;
   }
}