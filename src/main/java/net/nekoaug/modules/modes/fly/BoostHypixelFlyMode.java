package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventBlockBoundingBox;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMove;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.EventStep;
import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.MoveUtil;
import net.minecraft.block.BlockAir;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;

public class BoostHypixelFlyMode extends SimpleFlyMode {
   private int state = 1;
   private double moveSpeed = 0.0;
   private double lastDistance = 0.0;
   private int tickTimer = 0;

   public BoostHypixelFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      if (!mc.thePlayer.onGround) {
         return;
      }

      this.tickTimer = 0;
      double x = mc.thePlayer.posX;
      double y = mc.thePlayer.posY;
      double z = mc.thePlayer.posZ;

      for (int i = 0; i < 10; i++) {
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y, z, true));
      }

      double fallDistance = 3.0125;
      while (fallDistance > 0.0) {
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y + 0.0624986421, z, false));
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y + 0.0625, z, false));
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y + 0.0624986421, z, false));
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y + 1.3579E-6, z, false));
         fallDistance -= 0.0624986421;
      }

      mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y, z, true));
      mc.thePlayer.jump();
      mc.thePlayer.posY += 0.42;
      this.state = 1;
      this.moveSpeed = 0.1;
      this.lastDistance = 0.0;
   }

   @Override
   public void onMotion(EventMotion event) {
      this.tickTimer++;
      if (this.tickTimer >= 2) {
         mc.thePlayer.setPosition(mc.thePlayer.posX, mc.thePlayer.posY + 1.0E-5, mc.thePlayer.posZ);
         this.tickTimer = 0;
      }
      mc.thePlayer.motionY = 0.0;
   }

   @Override
   public void onPostMotion() {
      double xDist = mc.thePlayer.posX - mc.thePlayer.prevPosX;
      double zDist = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
      this.lastDistance = Math.sqrt(xDist * xDist + zDist * zDist);
   }

   @Override
   public void onMoveFlying(EventMove event) {
      if (!MoveUtil.isMoving()) {
         mc.thePlayer.motionX = 0.0;
         mc.thePlayer.motionZ = 0.0;
         return;
      }

      double amplifier = 1.0
         + (mc.thePlayer.isPotionActive(Potion.moveSpeed)
            ? 0.2 * (double)(mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier() + 1)
            : 0.0);
      double baseSpeed = 0.29 * amplifier;

      switch (this.state) {
         case 1:
            this.moveSpeed = (mc.thePlayer.isPotionActive(Potion.moveSpeed) ? 1.56 : 2.034) * baseSpeed;
            this.state++;
            break;
         case 2:
            this.moveSpeed *= 2.16;
            this.state++;
            break;
         case 3:
            this.moveSpeed = this.lastDistance
               - (mc.thePlayer.ticksExisted % 2 == 0 ? 0.0103 : 0.0123) * (this.lastDistance - baseSpeed);
            this.state++;
            break;
         default:
            this.moveSpeed = this.lastDistance - this.lastDistance / 159.8;
      }

      this.moveSpeed = Math.min(this.moveSpeed, 0.3);
      double yaw = MoveUtil.getDirection();
      mc.thePlayer.motionX = -Math.sin(yaw) * this.moveSpeed;
      mc.thePlayer.motionZ = Math.cos(yaw) * this.moveSpeed;
   }

   @Override
   public void onReadPacket(EventPacket event) {
      if (event.getPacket() instanceof S08PacketPlayerPosLook) {
         this.fly.setToggled(false);
         mc.thePlayer.addChatMessage(new ChatComponentText("[BoostHypixel-Fly] Setback detected."));
      }
   }

   @Override
   public void onSendPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer) {
         ((C03PacketPlayer)event.getPacket()).onGround = false;
      }
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      BlockPos pos = event.getBlockPos();
      if (event.getBlock() instanceof BlockAir && (double)pos.getY() < mc.thePlayer.posY) {
         event.setBoundingBox(AxisAlignedBB.fromBounds((double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), (double)pos.getX() + 1.0, mc.thePlayer.posY, (double)pos.getZ() + 1.0));
      }
   }

   @Override
   public void onJump(EventMoveInput event) {
      event.setJump(false);
   }

   @Override
   public void onStep(EventStep event) {
      event.setStepHeight(0.0F);
   }
}