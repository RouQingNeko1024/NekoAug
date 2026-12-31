package net.nekoaug.modules.modes.nofall;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3;
import net.nekoaug.events.EventBlockBoundingBox;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMove;
import net.nekoaug.events.EventPacket;
import net.nekoaug.modules.player.NoFall;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.utils.interfaces.MC;

class GroundSpoofNoFallMode extends NoFallMode {
   private final boolean forcedOnGround;
   private final Float minFallDistance;

   GroundSpoofNoFallMode(String str, NoFall noFall, boolean flag, Float f) {
      super(str, noFall);
      this.forcedOnGround = flag;
      this.minFallDistance = f;
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer) {
         if (this.minFallDistance != null && mc.thePlayer.fallDistance <= this.minFallDistance) {
            return;
         }

         ((C03PacketPlayer)event.getPacket()).setOnGround(this.forcedOnGround);
      }
   }
}

class IntervalGroundSpoofNoFallMode extends NoFallMode {
   private final double fallDivisor;
   private int packetCount;
   private boolean packetModify;

   IntervalGroundSpoofNoFallMode(String str, NoFall noFall, double d) {
      super(str, noFall);
      this.fallDivisor = d;
   }

   @Override
   public void onEnable() {
      this.packetCount = 0;
      this.packetModify = false;
   }

   @Override
   public void onUpdate() {
      EntityPlayerSP player = mc.thePlayer;
      int n = (int)((double)player.fallDistance / this.fallDivisor);
      if (n > this.packetCount) {
         this.packetCount = n;
         this.packetModify = true;
      }

      if (player.onGround) {
         this.packetCount = 0;
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (this.packetModify && event.getPacket() instanceof C03PacketPlayer) {
         ((C03PacketPlayer)event.getPacket()).setOnGround(true);
         this.packetModify = false;
      }
   }
}

class MotionFlagNoFallMode extends NoFallMode {
   MotionFlagNoFallMode(NoFall noFall) {
      super("MotionFlag", noFall);
   }

   @Override
   public void onUpdate() {
      if (mc.thePlayer.fallDistance > 3.0F) {
         mc.thePlayer.motionY = this.parent.motionFlagSpeed.getValue();
      }
   }
}

class PhaseNoFallMode extends NoFallMode {
   private Vec3 fallPos;
   private boolean pending;
   private int ticks;

   PhaseNoFallMode(NoFall noFall) {
      super("Phase", noFall);
   }

   @Override
   public void onUpdate() {
      EntityPlayerSP player = mc.thePlayer;
      if ((double)player.fallDistance > 3.0 + this.parent.phaseOffset.getValue()) {
         Vec3 vec3 = NoFallUtils.findCollision(5);
         if (vec3 != null && vec3.yCoord - player.motionY / 20.0 < player.posY) {
            mc.getTimer().timerSpeed = 0.05F;
            this.fallPos = vec3;
            this.pending = true;
            this.ticks = 0;
         }
      }
   }

   @Override
   public void onTick() {
      if (this.pending && this.fallPos != null) {
         if (++this.ticks >= 2) {
            NoFallUtils.send(new C03PacketPlayer.C04PacketPlayerPosition(this.fallPos.xCoord, this.fallPos.yCoord, this.fallPos.zCoord, true));
            mc.getTimer().timerSpeed = 1.0F;
            this.pending = false;
         }
      }
   }

   @Override
   public void onDisable() {
      mc.getTimer().timerSpeed = 1.0F;
      this.pending = false;
   }
}

class PacketNoFallMode extends NoFallMode {
   PacketNoFallMode(NoFall noFall) {
      super("Packet", noFall);
   }

   @Override
   public void onUpdate() {
      if (mc.thePlayer.fallDistance > 2.0F) {
         NoFallUtils.send(new C03PacketPlayer(true));
      }
   }
}

class CubeCraftNoFallMode extends NoFallMode {
   CubeCraftNoFallMode(NoFall noFall) {
      super("CubeCraft", noFall);
   }

   @Override
   public void onUpdate() {
      if (mc.thePlayer.fallDistance > 2.0F) {
         mc.thePlayer.onGround = false;
         NoFallUtils.send(new C03PacketPlayer(true));
      }
   }
}

class CancelNoFallMode extends NoFallMode {
   private boolean isFalling;

   CancelNoFallMode(NoFall noFall) {
      super("Cancel", noFall);
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer && mc.thePlayer.fallDistance > 3.0F) {
         this.isFalling = true;
         event.cancel();
      }
   }

   @Override
   public void onReadPacket(EventPacket event) {
      if (event.getPacket() instanceof S08PacketPlayerPosLook && this.isFalling) {
         S08PacketPlayerPosLook packet = (S08PacketPlayerPosLook)event.getPacket();
         NoFallUtils.send(new C03PacketPlayer.C04PacketPlayerPosition(packet.getX(), packet.getY(), packet.getZ(), true));
         this.isFalling = false;
      }
   }

   @Override
   public void onDisable() {
      mc.thePlayer.fallDistance = 0.0F;
      this.isFalling = false;
   }
}

class HypixelNoFallMode extends NoFallMode {
   private boolean jump;

   HypixelNoFallMode(NoFall noFall) {
      super("Hypixel", noFall);
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer.C04PacketPlayerPosition) {
         C03PacketPlayer.C04PacketPlayerPosition packet = (C03PacketPlayer.C04PacketPlayerPosition)event.getPacket();
         if (mc.thePlayer.fallDistance >= 3.3F) {
            this.jump = true;
         }

         if (this.jump && mc.thePlayer.onGround) {
            packet.setOnGround(false);
            if (!mc.gameSettings.keyBindJump.isKeyDown()) {
               mc.thePlayer.setPosition(packet.getPositionX(), packet.getPositionY() + 0.09, packet.getPositionZ());
            }

            this.jump = false;
         }
      }
   }
}

class HypixelFlagNoFallMode extends NoFallMode {
   private boolean isDamageFalling;

   HypixelFlagNoFallMode(NoFall noFall) {
      super("HypixelFlag", noFall);
   }

   @Override
   public void onEnable() {
      this.isDamageFalling = false;
   }

   @Override
   public void onUpdate() {
      if (mc.thePlayer.fallDistance > 3.0F) {
         this.isDamageFalling = true;
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer) {
         C03PacketPlayer packet = (C03PacketPlayer)event.getPacket();
         if (this.isDamageFalling && packet.isOnGround() && mc.thePlayer.onGround) {
            this.isDamageFalling = false;
            event.cancel();
            EntityPlayerSP player = mc.thePlayer;
            NoFallUtils.sendUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(player.posX, player.posY, player.posZ, false));
            NoFallUtils.sendUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(player.posX, player.posY, player.posZ - 23.0, true));
            NoFallUtils.sendUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(player.posX, player.posY, player.posZ, false));
         }
      }
   }
}

class HypixelTimerNoFallMode extends NoFallMode {
   private boolean restoreNextTick;

   HypixelTimerNoFallMode(NoFall noFall) {
      super("HypixelTimer", noFall);
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer) {
         C03PacketPlayer packet = (C03PacketPlayer)event.getPacket();
         if (NoFallUtils.findCollision(500) != null && mc.thePlayer.fallDistance - mc.thePlayer.motionY >= 3.3) {
            mc.getTimer().timerSpeed = 0.5F;
            packet.setOnGround(true);
            mc.thePlayer.fallDistance = 0.0F;
            this.restoreNextTick = true;
         }
      }
   }

   @Override
   public void onTick() {
      if (this.restoreNextTick) {
         mc.getTimer().timerSpeed = 1.0F;
         this.restoreNextTick = false;
      }
   }

   @Override
   public void onDisable() {
      mc.getTimer().timerSpeed = 1.0F;
   }
}

class SpartanNoFallMode extends NoFallMode {
   private int ticks;

   SpartanNoFallMode(NoFall noFall) {
      super("Spartan", noFall);
   }

   @Override
   public void onUpdate() {
      this.ticks++;
      if (mc.thePlayer.fallDistance > 1.5F && this.ticks >= 10) {
         EntityPlayerSP player = mc.thePlayer;
         NoFallUtils.send(new C03PacketPlayer.C04PacketPlayerPosition(player.posX, player.posY + 10.0, player.posZ, true));
         NoFallUtils.send(new C03PacketPlayer.C04PacketPlayerPosition(player.posX, player.posY - 10.0, player.posZ, true));
         this.ticks = 0;
      }
   }

   @Override
   public void onDisable() {
      this.ticks = 0;
   }
}

class VulcanFast288NoFallMode extends NoFallMode {
   VulcanFast288NoFallMode(NoFall noFall) {
      super("VulcanFast288", noFall);
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer.C04PacketPlayerPosition) {
         C03PacketPlayer.C04PacketPlayerPosition packet = (C03PacketPlayer.C04PacketPlayerPosition)event.getPacket();
         float fallDistance = mc.thePlayer.fallDistance;
         if (fallDistance > 2.5F && fallDistance < 50.0F && NoFallUtils.findCollision(500) != null) {
            packet.setOnGround(true);
            mc.thePlayer.motionX = 0.0;
            mc.thePlayer.motionZ = 0.0;
            mc.thePlayer.motionY = -99.887575;
            mc.thePlayer.setSneaking(true);
         }
      }
   }
}

class PolarNoFallMode extends NoFallMode {
   private boolean needSpoof;

   PolarNoFallMode(NoFall noFall) {
      super("Polar", noFall);
   }

   @Override
   public void onUpdate() {
      EntityPlayerSP player = mc.thePlayer;
      if (player.fallDistance - player.motionY > 2.5) {
         player.motionY = 0.0;
         player.fallDistance = 0.0F;
         this.needSpoof = true;
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (this.needSpoof && event.getPacket() instanceof C03PacketPlayer) {
         ((C03PacketPlayer)event.getPacket()).setOnGround(true);
         this.needSpoof = false;
      }
   }
}

class SentinelNoFallMode extends NoFallMode {
   private boolean needSpoof;

   SentinelNoFallMode(NoFall noFall) {
      super("Sentinel", noFall);
   }

   @Override
   public void onUpdate() {
      EntityPlayerSP player = mc.thePlayer;
      if (player.fallDistance - player.motionY > 3.0) {
         player.motionY = 0.0;
         player.fallDistance = 0.0F;
         player.motionX *= 0.8;
         player.motionZ *= 0.8;
         this.needSpoof = true;
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (this.needSpoof && event.getPacket() instanceof C03PacketPlayer) {
         ((C03PacketPlayer)event.getPacket()).setOnGround(true);
         this.needSpoof = false;
      }
   }
}

class IntaveNoFallMode extends NoFallMode {
   IntaveNoFallMode(NoFall noFall) {
      super("Intave", noFall);
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer
         && !mc.thePlayer.onGround
         && mc.thePlayer.fallDistance > 3.0F) {
         ((C03PacketPlayer)event.getPacket()).setOnGround(true);
      }
   }
}

class Grim2371NoFallMode extends NoFallMode {
   private boolean waitingForGround;
   private boolean shouldCancel;

   Grim2371NoFallMode(NoFall noFall) {
      super("Grim2371", noFall);
   }

   @Override
   public void onMotion(EventMotion event) {
      EntityPlayerSP player = mc.thePlayer;
      if (player.onGround || player.fallDistance < 2.5F) {
         this.waitingForGround = false;
         return;
      }

      if (!this.waitingForGround && player.fallDistance >= 2.5F) {
         this.waitingForGround = true;
         this.shouldCancel = true;
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer && this.shouldCancel && this.waitingForGround && mc.thePlayer.onGround) {
         event.cancel();
         NoFallUtils.send(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, true));
         this.shouldCancel = false;
         this.waitingForGround = false;
      }
   }
}

class Matrix62xNoFallMode extends NoFallMode {
   private boolean isFall;
   private boolean canSpoof;
   private int fallTicks;
   private double lastMotionY;

   Matrix62xNoFallMode(NoFall noFall) {
      super("Matrix6.2.X", noFall);
   }

   @Override
   public void onUpdate() {
      EntityPlayerSP player = mc.thePlayer;
      if (this.isFall) {
         player.motionX = 0.0;
         player.jumpMovementFactor = 0.0F;
         player.motionZ = 0.0;
      }

      if (player.onGround) {
         this.isFall = false;
      }

      if (player.fallDistance - player.motionY > 3.0) {
         this.isFall = true;
         if (this.fallTicks == 0) {
            this.lastMotionY = player.motionY;
         }

         player.motionY = 0.0;
         player.motionX = 0.0;
         player.motionZ = 0.0;
         player.jumpMovementFactor = 0.0F;
         player.fallDistance = 3.2F;
         if (this.fallTicks >= 8 && this.fallTicks <= 9) {
            this.canSpoof = true;
         }

         this.fallTicks++;
      }

      if (this.fallTicks > 12 && !player.onGround) {
         player.motionY = this.lastMotionY;
         player.fallDistance = 0.0F;
         this.fallTicks = 0;
         this.canSpoof = false;
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer && this.canSpoof) {
         ((C03PacketPlayer)event.getPacket()).setOnGround(true);
         this.canSpoof = false;
      }
   }
}

class Matrix62xPacketNoFallMode extends NoFallMode {
   Matrix62xPacketNoFallMode(NoFall noFall) {
      super("Matrix6.2.X-Packet", noFall);
   }

   @Override
   public void onUpdate() {
      EntityPlayerSP player = mc.thePlayer;
      if (!player.onGround && player.fallDistance - player.motionY > 3.0) {
         float timer = mc.getTimer().timerSpeed;
         timer *= timer < 0.6F ? 0.25F : 0.5F;
         mc.getTimer().timerSpeed = Math.max(timer, 0.2F);

         for (int i = 0; i < 5; i++) {
            NoFallUtils.send(new C03PacketPlayer(false));
         }

         NoFallUtils.send(new C03PacketPlayer(true));
         NoFallUtils.send(new C03PacketPlayer(false));
         NoFallUtils.send(new C03PacketPlayer(false));
         player.fallDistance = 0.0F;
      }
   }

   @Override
   public void onDisable() {
      mc.getTimer().timerSpeed = 1.0F;
   }
}

class Matrix663NoFallMode extends NoFallMode {
   private boolean matrixSend;

   Matrix663NoFallMode(NoFall noFall) {
      super("Matrix6.6.3", noFall);
   }

   @Override
   public void onUpdate() {
      EntityPlayerSP player = mc.thePlayer;
      Vec3 vec3 = NoFallUtils.findCollision(60);
      double d = vec3 == null ? 0.0 : vec3.yCoord;
      if (player.fallDistance - player.motionY > 3.0
         || Math.abs(d - player.posY) < 3.0 && player.fallDistance - player.motionY > 2.0) {
         player.fallDistance = 0.0F;
         this.matrixSend = true;
         if (this.parent.safeNoFall.getValue()) {
            mc.getTimer().timerSpeed = 0.3F;
            player.motionX *= 0.5;
            player.motionZ *= 0.5;
         } else {
            mc.getTimer().timerSpeed = 0.5F;
         }
      } else {
         mc.getTimer().timerSpeed = 1.0F;
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer && this.matrixSend) {
         this.matrixSend = false;
         Vec3 vec3 = NoFallUtils.findCollision(60);
         if (vec3 == null) {
            return;
         }

         if (Math.abs(vec3.yCoord - mc.thePlayer.posY) > 2.0) {
            event.cancel();
            EntityPlayerSP player = mc.thePlayer;
            NoFallUtils.send(new C03PacketPlayer.C04PacketPlayerPosition(player.posX, player.posY, player.posZ, true));
            NoFallUtils.send(new C03PacketPlayer(false));
         }
      }
   }

   @Override
   public void onDisable() {
      mc.getTimer().timerSpeed = 1.0F;
      this.matrixSend = false;
   }
}

class MatrixCollideNoFallMode extends NoFallMode {
   private boolean needSpoof;

   MatrixCollideNoFallMode(NoFall noFall) {
      super("MatrixCollide", noFall);
   }

   @Override
   public void onUpdate() {
      EntityPlayerSP player = mc.thePlayer;
      if ((double)player.fallDistance - player.motionY > 3.0) {
         player.motionY = 0.0;
         player.fallDistance = 0.0F;
         player.motionX *= 0.1;
         player.motionZ *= 0.1;
         this.needSpoof = true;
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (this.needSpoof && event.getPacket() instanceof C03PacketPlayer) {
         ((C03PacketPlayer)event.getPacket()).setOnGround(true);
         this.needSpoof = false;
      }
   }
}

class MatrixNewNoFallMode extends NoFallMode {
   MatrixNewNoFallMode(NoFall noFall) {
      super("MatrixNew", noFall);
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer) {
         C03PacketPlayer packet = (C03PacketPlayer)event.getPacket();
         EntityPlayerSP player = mc.thePlayer;
         if (!packet.isOnGround() && player.fallDistance - player.motionY > 3.0) {
            mc.getTimer().timerSpeed = 0.3F;
            packet.setOnGround(true);
            player.fallDistance = 0.0F;
         }

         mc.getTimer().timerSpeed = player.fallDistance > 3.5F ? 0.3F : 1.0F;
         AxisAlignedBB axisAlignedBB = player.getEntityBoundingBox().offset(0.0, player.motionY, 0.0);
         if (!mc.theWorld.getCollidingBoundingBoxes(player, axisAlignedBB).isEmpty()
            && !packet.isOnGround()
            && player.motionY < -0.6) {
            packet.setOnGround(true);
            player.onGround = true;
         }
      }
   }

   @Override
   public void onDisable() {
      mc.getTimer().timerSpeed = 1.0F;
   }
}

class LatestVulcanNoFallMode extends NoFallMode {
   private boolean isFixed;
   private int count;

   LatestVulcanNoFallMode(NoFall noFall) {
      super("LatestVulcan", noFall);
   }

   @Override
   public void onMotion(EventMotion event) {
      EntityPlayerSP player = mc.thePlayer;
      if (player.onGround && this.isFixed) {
         this.isFixed = false;
         this.count = 0;
         mc.getTimer().timerSpeed = 1.0F;
      }

      if (player.fallDistance > 2.0F) {
         this.isFixed = true;
         mc.getTimer().timerSpeed = 0.9F;
      }

      if (player.fallDistance > 2.9F) {
         NoFallUtils.send(new C03PacketPlayer(true));
         player.motionY = -0.1;
         player.fallDistance = 0.0F;
         player.motionY *= 1.1;
         this.count++;
      }
   }

   @Override
   public void onDisable() {
      mc.getTimer().timerSpeed = 1.0F;
   }
}

class OldVulcanNoFallMode extends NoFallMode {
   private boolean vulcanNoFall;
   private boolean vulcanCantNoFall;
   private boolean nextSpoof;
   private boolean doSpoof;

   OldVulcanNoFallMode(NoFall noFall) {
      super("OldVulcan", noFall);
   }

   @Override
   public void onUpdate() {
      EntityPlayerSP player = mc.thePlayer;
      if (player.fallDistance > 3.25F) {
         this.vulcanNoFall = true;
      }

      if (this.vulcanNoFall && player.onGround && this.vulcanCantNoFall) {
         this.vulcanCantNoFall = false;
         this.vulcanNoFall = false;
      }

      if (this.vulcanCantNoFall) {
         return;
      }

      if (this.nextSpoof) {
         player.motionY = -0.1;
         player.fallDistance = -0.1F;
         MoveUtil.strafe(0.3F);
         this.nextSpoof = false;
      }

      if (player.fallDistance > 3.5625F) {
         player.fallDistance = 0.0F;
         this.doSpoof = true;
         this.nextSpoof = true;
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer && this.doSpoof) {
         C03PacketPlayer packet = (C03PacketPlayer)event.getPacket();
         packet.setOnGround(true);
         this.doSpoof = false;
         double d = (double)Math.round(mc.thePlayer.posY * 2.0) / 2.0;
         packet.setPositionY(d);
         mc.thePlayer.setPosition(mc.thePlayer.posX, d, mc.thePlayer.posZ);
      }
   }
}

class AACNoFallMode extends NoFallMode {
   private int state;

   AACNoFallMode(NoFall noFall) {
      super("AAC", noFall);
   }

   @Override
   public void onEnable() {
      this.state = 1;
   }

   @Override
   public void onUpdate() {
      EntityPlayerSP player = mc.thePlayer;
      if (player.fallDistance > 2.0F) {
         NoFallUtils.send(new C03PacketPlayer(true));
         this.state = 2;
      } else if (this.state == 2 && player.fallDistance < 2.0F) {
         player.motionY = 0.1;
         this.state = 3;
      } else if (this.state == 3) {
         player.motionY = 0.1;
         this.state = 4;
      } else if (this.state == 4) {
         player.motionY = 0.1;
         this.state = 5;
      } else if (this.state == 5) {
         player.motionY = 0.1;
         this.state = 1;
      }
   }
}

class AAC3311NoFallMode extends NoFallMode {
   AAC3311NoFallMode(NoFall noFall) {
      super("AAC3.3.11", noFall);
   }

   @Override
   public void onUpdate() {
      EntityPlayerSP player = mc.thePlayer;
      if (player.fallDistance > 2.0F) {
         player.motionX = 0.0;
         player.motionZ = 0.0;
         NoFallUtils.send(new C03PacketPlayer.C04PacketPlayerPosition(player.posX, player.posY - 10.0E-4, player.posZ, player.onGround));
         NoFallUtils.send(new C03PacketPlayer(true));
      }
   }
}

class AAC44XFlagNoFallMode extends NoFallMode {
   AAC44XFlagNoFallMode(NoFall noFall) {
      super("AAC4.4.X-Flag", noFall);
   }

   @Override
   public void onReadPacket(EventPacket event) {
      if (event.getPacket() instanceof S12PacketEntityVelocity) {
         S12PacketEntityVelocity packet = (S12PacketEntityVelocity)event.getPacket();
         if (packet.getEntityID() == mc.thePlayer.getEntityId() && mc.thePlayer.fallDistance > 1.8F) {
            packet.setMotionY((int)((double)packet.getMotionY() * -0.1));
         }
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer && mc.thePlayer.fallDistance > 1.6F) {
         ((C03PacketPlayer)event.getPacket()).setOnGround(true);
      }
   }
}

class AAC5014NoFallMode extends NoFallMode {
   private boolean aac5Check;
   private boolean aac5DoFlag;
   private int aac5Timer;

   AAC5014NoFallMode(NoFall noFall) {
      super("AAC5.0.14", noFall);
   }

   @Override
   public void onUpdate() {
      EntityPlayerSP player = mc.thePlayer;
      double d = 0.0;
      if (player.motionY - 1.5 < d) {
         while (player.motionY - 1.5 < d) {
            BlockPos blockPos = new BlockPos(player.posX, player.posY + d, player.posZ);
            IBlockState blockState = mc.theWorld.getBlockState(blockPos);
            if (blockState.getBlock().getCollisionBoundingBox(mc.theWorld, blockState, blockPos.getX(), blockPos.getY(), blockPos.getZ()) != null) {
               d = -999.9;
               this.aac5Check = true;
            }

            d -= 0.5;
         }
      }

      if (player.onGround) {
         player.fallDistance = -2.0F;
         this.aac5Check = false;
      }

      this.aac5Timer--;
      if (this.aac5Check && player.fallDistance > 2.5F && !player.onGround) {
         this.aac5DoFlag = true;
         this.aac5Timer = 18;
      } else if (this.aac5Timer < 2) {
         this.aac5DoFlag = false;
      }

      if (this.aac5DoFlag) {
         NoFallUtils.send(new C03PacketPlayer.C04PacketPlayerPosition(player.posX, player.posY + (player.onGround ? 0.5 : 0.42), player.posZ, true));
      }
   }
}

class AAC504NoFallMode extends NoFallMode {
   private boolean isDamageFalling;

   AAC504NoFallMode(NoFall noFall) {
      super("AAC5.0.4", noFall);
   }

   @Override
   public void onUpdate() {
      if (mc.thePlayer.fallDistance > 3.0F) {
         this.isDamageFalling = true;
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer) {
         C03PacketPlayer packet = (C03PacketPlayer)event.getPacket();
         if (this.isDamageFalling && packet.isOnGround() && mc.thePlayer.onGround) {
            this.isDamageFalling = false;
            packet.setOnGround(true);
            mc.thePlayer.onGround = false;
            double d = packet.getPositionY() + 1.0;
            packet.setPositionY(d);
            NoFallUtils.sendUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(packet.getPositionX(), d - 1.0784, packet.getPositionZ(), false));
            NoFallUtils.sendUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(packet.getPositionX(), d - 0.5, packet.getPositionZ(), true));
         }
      }
   }
}

class AACv4NoFallMode extends NoFallMode {
   private boolean aac4FakeLag;
   private boolean packetModify;
   private final List<C03PacketPlayer> aac4Packets = new ArrayList<>();

   AACv4NoFallMode(NoFall noFall) {
      super("AACv4", noFall);
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer && this.aac4FakeLag) {
         C03PacketPlayer packet = (C03PacketPlayer)event.getPacket();
         event.cancel();
         if (this.packetModify) {
            packet.setOnGround(true);
            this.packetModify = false;
         }

         this.aac4Packets.add(packet);
      }
   }

   @Override
   public void onMotion(EventMotion event) {
      EntityPlayerSP player = mc.thePlayer;
      if (!this.inVoid()) {
         if (this.aac4FakeLag) {
            this.flush();
         }

         return;
      }

      if (player.onGround && this.aac4FakeLag) {
         this.flush();
         return;
      }

      if (player.fallDistance > 2.5F && this.aac4FakeLag) {
         this.packetModify = true;
         player.fallDistance = 0.0F;
      }

      if (!this.inAir(4.0, 1.0) && !this.aac4FakeLag) {
         this.aac4FakeLag = true;
      }
   }

   private void flush() {
      for (C03PacketPlayer packet : this.aac4Packets) {
         NoFallUtils.sendUnchecked(packet);
      }

      this.aac4Packets.clear();
      this.aac4FakeLag = false;
      this.packetModify = false;
   }

   private boolean inVoid() {
      EntityPlayerSP player = mc.thePlayer;
      if (player.posY < 0.0) {
         return false;
      }

      for (int i = 0; (double)i < player.posY + 2.0; i += 2) {
         AxisAlignedBB axisAlignedBB = new AxisAlignedBB(player.posX, player.posY, player.posZ, player.posX, (double)i, player.posZ);
         if (!mc.theWorld.getCollidingBoundingBoxes(player, axisAlignedBB).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private boolean inAir(double height, double plus) {
      EntityPlayerSP player = mc.thePlayer;
      for (double x = player.posX - 0.35; x < player.posX + 0.35; x += 0.35) {
         for (double z = player.posZ - 0.35; z < player.posZ + 0.35; z += 0.35) {
            for (double y = player.posY - plus; y < player.posY + height; y += 0.35) {
               AxisAlignedBB axisAlignedBB = new AxisAlignedBB(x, y, z, x + 0.35, y + 0.35, z + 0.35);
               if (!mc.theWorld.getCollidingBoundingBoxes(player, axisAlignedBB).isEmpty()) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   @Override
   public void onDisable() {
      this.flush();
   }
}

class LAACNoFallMode extends NoFallMode {
   private boolean jumped;

   LAACNoFallMode(NoFall noFall) {
      super("LAAC", noFall);
   }

   @Override
   public void onUpdate() {
      EntityPlayerSP player = mc.thePlayer;
      if (player.onGround) {
         this.jumped = false;
      }

      if (player.motionY > 0.0) {
         this.jumped = true;
      }

      if (!this.jumped && player.onGround && !player.isOnLadder() && !player.isInWater() && !player.isInWeb) {
         player.motionY = -6.0;
      }
   }

   @Override
   public void onJump() {
      this.jumped = true;
   }

   @Override
   public void onMove(EventMove event) {
      EntityPlayerSP player = mc.thePlayer;
      if (!this.jumped && !player.onGround && !player.isOnLadder() && !player.isInWater() && !player.isInWeb && player.motionY < 0.0) {
         player.motionX = 0.0;
         player.motionZ = 0.0;
         event.setForward(0.0F);
         event.setStrafe(0.0F);
      }
   }
}

class HypixelBlinkNoFallMode extends NoFallMode {
   private boolean enabled;
   private boolean wasOnGround;
   private final List<C03PacketPlayer> queue = new ArrayList<>();

   HypixelBlinkNoFallMode(NoFall noFall) {
      super("HypixelBlink", noFall);
   }

   @Override
   public void onUpdate() {
      EntityPlayerSP player = mc.thePlayer;
      if (player.onGround) {
         this.wasOnGround = true;
         if (this.enabled) {
            this.unblink();
         }
      } else if (this.wasOnGround) {
         this.wasOnGround = false;
         if (player.motionY < 0.0 && NoFallUtils.findCollision(60) != null) {
            this.enabled = true;
         }
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (this.enabled && event.getPacket() instanceof C03PacketPlayer) {
         C03PacketPlayer packet = (C03PacketPlayer)event.getPacket();
         packet.setOnGround(true);
         event.cancel();
         this.queue.add(packet);
      }
   }

   private void unblink() {
      for (C03PacketPlayer packet : this.queue) {
         NoFallUtils.sendUnchecked(packet);
      }

      this.queue.clear();
      this.enabled = false;
   }

   @Override
   public void onDisable() {
      this.unblink();
   }
}

class BlinkNoFallMode extends NoFallMode {
   private boolean blinked;
   private final List<C03PacketPlayer> queue = new ArrayList<>();

   BlinkNoFallMode(NoFall noFall) {
      super("Blink", noFall);
   }

   @Override
   public void onUpdate() {
      EntityPlayerSP player = mc.thePlayer;
      if (!this.blinked && player.fallDistance > 2.5F && player.motionY < 0.0) {
         this.blinked = true;
      }

      if (this.blinked && player.onGround) {
         this.flush();
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (this.blinked && event.getPacket() instanceof C03PacketPlayer) {
         C03PacketPlayer packet = (C03PacketPlayer)event.getPacket();
         event.cancel();
         packet.setOnGround(mc.thePlayer.ticksExisted % 2 == 0);
         this.queue.add(packet);
      }
   }

   private void flush() {
      for (C03PacketPlayer packet : this.queue) {
         NoFallUtils.sendUnchecked(packet);
      }

      this.queue.clear();
      this.blinked = false;
   }

   @Override
   public void onDisable() {
      this.flush();
   }
}

class MLGNoFallMode extends NoFallMode {
   private BlockPos target;
   private int slot = -1;
   private int cooldown;

   MLGNoFallMode(NoFall noFall) {
      super("MLG", noFall);
   }

   @Override
   public void onUpdate() {
      EntityPlayerSP player = mc.thePlayer;
      if (this.cooldown > 0) {
         this.cooldown--;
      }

      if (player.onGround) {
         this.target = null;
         return;
      }

      if (player.fallDistance < 3.0F || player.motionY >= 0.0) {
         return;
      }

      if (this.target == null) {
         Vec3 vec3 = NoFallUtils.findCollision(60);
         if (vec3 == null) {
            return;
         }

         this.slot = this.findMlgSlot();
         if (this.slot < 0) {
            return;
         }

         this.target = new BlockPos(vec3.xCoord, vec3.yCoord - 0.01, vec3.zCoord);
      }

      double d = player.posY - ((double)this.target.getY() + 1.0);
      if (this.cooldown == 0 && d > 0.0 && d < 3.0) {
         int n = player.inventory.currentItem;
         if (n != this.slot) {
            player.inventory.currentItem = this.slot;
            player.sendQueue.addToSendQueue(new C09PacketHeldItemChange(this.slot));
         }

         ItemStack itemStack = player.inventory.getCurrentItem();
         if (itemStack != null) {
            mc.playerController.onPlayerRightClick(
               player,
               mc.theWorld,
               itemStack,
               this.target,
               EnumFacing.UP,
               new Vec3((double)this.target.getX() + 0.5, (double)this.target.getY() + 1.0, (double)this.target.getZ() + 0.5)
            );
            player.swingItem();
            this.cooldown = 5;
         }
      }
   }

   private int findMlgSlot() {
      for (int i = 0; i < 9; i++) {
         ItemStack itemStack = mc.thePlayer.inventory.mainInventory[i];
         if (itemStack != null) {
            Item item = itemStack.getItem();
            if (item == Items.water_bucket || Item.getIdFromItem(item) == 30) {
               return i;
            }
         }
      }

      return -1;
   }

   @Override
   public void onDisable() {
      this.target = null;
   }
}
