package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMove;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.EventPacket;
import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.MoveUtil;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.util.BlockPos;

public class VerusDamageFlyMode extends SimpleFlyMode {
   private int ticks = 0;
   private int ticks2 = 0;

   public VerusDamageFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.ticks = 0;
      this.ticks2 = 1;
   }

   @Override
   public void onMotion(EventMotion event) {
      String mode = this.fly.verusDamageBoostMode.getSelectedValue();
      if (mode.equals("Boost1")) {
         this.ticks++;
         if (this.ticks == 3) {
            double x = mc.thePlayer.posX;
            double y = mc.thePlayer.posY;
            double z = mc.thePlayer.posZ;
            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y + 3.25, z, false));
            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(x, y, z, false));
            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer(true));
            mc.getTimer().timerSpeed = 0.4F;
            mc.thePlayer.jump();
         } else if (this.ticks == 4) {
            mc.thePlayer.motionY += 0.3;
         }
      } else if (mode.equals("Boost2")) {
         this.ticks++;
      }
   }

   @Override
   public void onMoveFlying(EventMove event) {
      String mode = this.fly.verusDamageBoostMode.getSelectedValue();
      if (mode.equals("Boost1")) {
         BlockPos pos = new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - 1.5, mc.thePlayer.posZ);
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C08PacketPlayerBlockPlacement(pos, 1, new ItemStack(Blocks.stone), 0.0F, (float)ThreadLocalRandom.current().nextDouble(0.5, 0.94), 0.0F));
         if (this.ticks < 3) {
            event.cancel();
         }
         if (this.ticks > 4) {
            mc.thePlayer.motionY = 0.0684;
         }
         if (this.ticks <= 25) {
            mc.getTimer().timerSpeed = 0.8F;
            mc.thePlayer.motionX = 0.0;
            mc.thePlayer.motionZ = 0.0;
            MoveUtil.strafe((float)this.fly.verusSpeed.getValue());
         } else {
            MoveUtil.strafe(0.29F);
         }
      } else if (mode.equals("Boost2")) {
         if (this.ticks < 3) {
            event.cancel();
         }
         if (this.ticks == 3) {
            double x = mc.thePlayer.posX;
            double y = mc.thePlayer.posY;
            double z = mc.thePlayer.posZ;
            BlockPos pos = new BlockPos(x, y - 1.5, z);
            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C08PacketPlayerBlockPlacement(pos, 1, new ItemStack(Blocks.stone), 0.0F, (float)ThreadLocalRandom.current().nextDouble(0.5, 0.94), 0.0F));
            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C06PacketPlayerPosLook(x, y + ThreadLocalRandom.current().nextDouble(3.0, 3.07), z, mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch, false));
            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C06PacketPlayerPosLook(x, y, z, mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch, false));
            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C06PacketPlayerPosLook(x, y, z, mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch, true));
            mc.getTimer().timerSpeed = 0.25F;
         }
         if (mc.thePlayer.hurtTime > 2) {
            mc.thePlayer.motionY += 0.4;
            mc.getTimer().timerSpeed = 1.0F;
            MoveUtil.strafe((float)this.fly.verusSpeed.getValue());
         }
         if (mc.thePlayer.hurtTime == 3) {
            mc.thePlayer.motionY = 0.42;
         }
         if (mc.thePlayer.hurtTime == 0) {
            MoveUtil.strafe(0.36F);
            if (mc.thePlayer.fallDistance > 0.0F) {
               mc.thePlayer.motionY = 0.0;
            }
         }
      }
   }

   @Override
   public void onUpdate() {
      if (this.fly.verusDamageBoostMode.getSelectedValue().equals("Boost3")) {
         if (this.ticks2 == 1) {
            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C0BPacketEntityAction(mc.thePlayer, C0BPacketEntityAction.Action.START_SPRINTING));
            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, true));
            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + 3.42, mc.thePlayer.posZ, false));
            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, false));
            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, true));
            mc.getTimer().timerSpeed = 0.15F;
            mc.thePlayer.jump();
            mc.thePlayer.onGround = true;
         } else if (this.ticks2 == 2) {
            mc.getTimer().timerSpeed = 1.0F;
         }

         if (mc.thePlayer.onGround) {
            mc.thePlayer.jump();
         }
         if (mc.thePlayer.fallDistance > 1.0F) {
            mc.thePlayer.motionY = -(mc.thePlayer.posY - Math.floor(mc.thePlayer.posY));
         }
         if (mc.thePlayer.motionY == 0.0) {
            mc.thePlayer.jump();
            mc.thePlayer.onGround = true;
            mc.thePlayer.fallDistance = 0.0F;
         }
         if (this.ticks2 < 25) {
            MoveUtil.strafe((float)this.fly.verusSpeed.getValue());
         } else {
            if (this.ticks2 == 25) {
               MoveUtil.strafe(0.48F);
            }
            if (this.fly.verusDamageReDamage.getValue()) {
               this.ticks2 = 1;
            }
            MoveUtil.strafe();
         }
         this.ticks2++;
      }
   }

   @Override
   public void onSendPacket(EventPacket event) {
      String mode = this.fly.verusDamageBoostMode.getSelectedValue();
      if ((mode.equals("Boost1") || mode.equals("Boost2")) && event.getPacket() instanceof C03PacketPlayer && this.ticks < 3) {
         ((C03PacketPlayer)event.getPacket()).onGround = true;
      }
   }

   @Override
   public void onJump(EventMoveInput event) {
      if (this.fly.verusDamageBoostMode.getSelectedValue().equals("Boost1")) {
         event.setJump(false);
      }
   }
}