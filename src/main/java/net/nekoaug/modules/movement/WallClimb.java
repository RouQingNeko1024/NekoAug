package net.nekoaug.modules.movement;

import java.awt.Color;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.nekoaug.events.EventBlockBoundingBox;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.BlockBoundingBoxListener;
import net.nekoaug.events.listeners.MotionListener;
import net.nekoaug.events.listeners.MoveEntityListener;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.StringValue;
import net.nekoaug.utils.MoveUtil;

public class WallClimb extends Module implements MotionListener, MoveEntityListener, PacketListener, BlockBoundingBoxListener {
   public final StringValue mode = new StringValue(this, "Mode", "Simple", new String[]{"Simple", "CheckerClimb", "Clip", "AAC3.3.12", "AACGlide"});
   public final StringValue clipMode = (StringValue)new StringValue(this, "ClipMode", "Fast", new String[]{"Jump", "Fast"}).withVisibility(() -> this.mode.getSelectedValue().equals("Clip"));
   public final DoubleValue checkerClimbMotion = (DoubleValue)new DoubleValue(this, "CheckerClimbMotion", 0.0, 0.0, 1.0, 2).withVisibility(() -> this.mode.getSelectedValue().equals("CheckerClimb"));
   private boolean glitch = false;
   private int waited = 0;

   public WallClimb() {
      super("WallClimb", "爬山", new Color(100, 180, 200), Categorys.MOVEMENT);
   }

   public String getMode() {
      return this.mode.getSelectedValue();
   }

   public boolean isGlitch() {
      return this.glitch;
   }

   public void setGlitch(boolean flag) {
      this.glitch = flag;
   }

   public int getWaited() {
      return this.waited;
   }

   public void setWaited(int n) {
      this.waited = n;
   }

   public String getClipMode() {
      return this.clipMode.getSelectedValue();
   }

   public double getCheckerClimbMotion() {
      return this.checkerClimbMotion.getValue();
   }

   private boolean inLiquid() {
      return mc.thePlayer.isInWater() || mc.thePlayer.isInLava();
   }

   public void onEnable() {
      this.glitch = false;
      this.waited = 0;
   }

   public void onDisable() {
      this.glitch = false;
      this.waited = 0;
   }

   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)18);
      this.toggleEventSubscription((byte)20);
      this.toggleEventSubscription((byte)26);
      this.toggleEventSubscription((byte)3);
   }

   public void onMoveEntity(EventMoveEntity event) {
      if (mc.thePlayer == null) {
         return;
      }
      if (!mc.thePlayer.isCollidedHorizontally || mc.thePlayer.isOnLadder() || this.inLiquid()) {
         return;
      }
      if (this.getMode().equals("Simple")) {
         event.setY(0.2);
         mc.thePlayer.motionY = 0.0;
      }
   }

   public void onMotion() {
      if (mc.thePlayer == null) {
         return;
      }
      String s = this.getMode().toLowerCase();
      if (s.equals("clip")) {
         if (mc.thePlayer.motionY < 0.0) {
            this.glitch = true;
         }
         if (mc.thePlayer.isCollidedHorizontally) {
            String clip = this.getClipMode().toLowerCase();
            if (clip.equals("jump")) {
               if (mc.thePlayer.onGround) {
                  mc.thePlayer.jump();
               }
            } else if (clip.equals("fast")) {
               if (mc.thePlayer.onGround) {
                  mc.thePlayer.motionY = 0.42;
               } else if (mc.thePlayer.motionY < 0.0) {
                  mc.thePlayer.motionY = -0.3;
               }
            }
         }
      } else if (s.equals("checkerclimb")) {
         boolean inside = this.collideBlockIntersects(mc.thePlayer.getEntityBoundingBox());
         double d = this.getCheckerClimbMotion();
         if (inside && d != 0.0) {
            mc.thePlayer.motionY = d;
         }
      } else if (s.equals("aac3.3.12")) {
         if (mc.thePlayer.isCollidedHorizontally && !mc.thePlayer.isOnLadder()) {
            this.waited++;
            if (this.waited == 1 || this.waited == 12 || this.waited == 23) {
               mc.thePlayer.motionY = 0.43;
            }
            if (this.waited == 29) {
               mc.thePlayer.setPosition(mc.thePlayer.posX, mc.thePlayer.posY + 0.5, mc.thePlayer.posZ);
            }
            if (this.waited >= 30) {
               this.waited = 0;
            }
         } else if (mc.thePlayer.onGround) {
            this.waited = 0;
         }
      } else if (s.equals("aacglide")) {
         if (!mc.thePlayer.isCollidedHorizontally || mc.thePlayer.isOnLadder()) {
            return;
         }
         mc.thePlayer.motionY = -0.19;
      }
   }

   public void onMotion(EventMotion event) {
   }

   public void onPacket2(EventPacket event) {
      if (mc.thePlayer == null) {
         return;
      }
      if (!(event.getPacket() instanceof C03PacketPlayer)) {
         return;
      }
      if (!this.glitch) {
         return;
      }
      C03PacketPlayer packet = (C03PacketPlayer) event.getPacket();
      double d = MoveUtil.getDirection();
      packet.setPositionX(packet.getPositionX() - Math.sin(d) * 1.0E-8);
      packet.setPositionZ(packet.getPositionZ() + Math.cos(d) * 1.0E-8);
      this.glitch = false;
   }

   public void onPacket(EventPacket event) {
   }

   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (mc.thePlayer == null) {
         return;
      }
      String s = this.getMode().toLowerCase();
      if (s.equals("checkerclimb")) {
         if (event.getBlockPos().getY() > mc.thePlayer.posY) {
            event.setBoundingBox(null);
         }
      } else if (s.equals("clip")) {
         if (event.getBlock() == Blocks.air && event.getBlockPos().getY() < mc.thePlayer.posY && mc.thePlayer.isCollidedHorizontally && !mc.thePlayer.isOnLadder() && !this.inLiquid()) {
            event.setBoundingBox(AxisAlignedBB.fromBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0).offset(mc.thePlayer.posX, (double)((int)mc.thePlayer.posY) - 1.0, mc.thePlayer.posZ));
         }
      }
   }

   private boolean collideBlockIntersects(AxisAlignedBB box) {
      int minX = MathHelper.floor_double(box.minX);
      int maxX = MathHelper.floor_double(box.maxX);
      int minY = MathHelper.floor_double(box.minY);
      int maxY = MathHelper.floor_double(box.maxY);
      int minZ = MathHelper.floor_double(box.minZ);
      int maxZ = MathHelper.floor_double(box.maxZ);
      for (int x = minX; x <= maxX; x++) {
         for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
               Block block = mc.theWorld.getBlockState(new BlockPos(x, y, z)).getBlock();
               if (block != Blocks.air) {
                  AxisAlignedBB bb = block.getCollisionBoundingBox(mc.theWorld, mc.theWorld.getBlockState(new BlockPos(x, y, z)), x, y, z);
                  if (bb != null && box.intersectsWith(bb.offset(x, y, z))) {
                     return true;
                  }
               }
            }
         }
      }
      return false;
   }
}
