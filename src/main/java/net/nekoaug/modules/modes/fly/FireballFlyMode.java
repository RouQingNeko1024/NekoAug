package net.nekoaug.modules.modes.fly;

import net.nekoaug.NekoAug;
import net.nekoaug.events.EventMotion;
import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.utils.player.SilentSlotManager;
import net.nekoaug.utils.rotation.Rotation;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.util.BlockPos;

public class FireballFlyMode extends SimpleFlyMode {
   private int actionTick = 0;

   public FireballFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.actionTick = 0;
      this.fly.wasFired = false;
      this.fly.hasFirePos = false;
   }

   @Override
   public void onDisable() {
      if (mc.thePlayer != null) {
         SilentSlotManager.resetSlot(mc.thePlayer.inventory.currentItem);
      }
      this.actionTick = 0;
   }

   private int findFireballSlot() {
      for (int i = 0; i < 9; i++) {
         ItemStack stack = mc.thePlayer.inventory.mainInventory[i];
         if (stack != null && stack.getItem() == Items.fire_charge) {
            return i;
         }
      }
      return -1;
   }

   private void selectFireballSlot(int slot) {
      if (slot >= 0 && !"Off".equals(this.fly.fireballAuto.getSelectedValue())) {
         SilentSlotManager.requestSlot(this.fly, (short)-1000, slot);
      }
   }

   @Override
   public void onMotion(EventMotion event) {
      if (mc.thePlayer == null) {
         return;
      }
      int slot = this.findFireballSlot();
      if (slot >= 0) {
         this.selectFireballSlot(slot);
      }
   }

   @Override
   public void onPostMotion() {
      if (mc.thePlayer == null) {
         return;
      }
      int slot = this.findFireballSlot();
      if (slot < 0) {
         return;
      }
      float yaw;
      float pitch;
      if ("Custom".equals(this.fly.fireballPitchMode.getSelectedValue())) {
         yaw = this.fly.fireballInvertYaw.getValue()
            ? mc.thePlayer.rotationYaw + 180.0F
            : mc.thePlayer.rotationYaw;
         pitch = (float)this.fly.fireballPitch.getValue();
      } else if (this.fly.hasFirePos) {
         double dx = this.fly.firePosX + 0.5 - mc.thePlayer.posX;
         double dz = this.fly.firePosZ + 0.5 - mc.thePlayer.posZ;
         double dy = this.fly.firePosY + 0.5 - (mc.thePlayer.posY + (double)mc.thePlayer.getEyeHeight());
         double dist = Math.sqrt(dx * dx + dz * dz);
         yaw = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
         pitch = (float)(-Math.toDegrees(Math.atan2(dy, dist)));
      } else {
         return;
      }
      yaw = net.minecraft.util.MathHelper.wrapAngleTo180_float(yaw);
      NekoAug.getInstance().getRotationController().requestRotation(new Rotation(yaw, pitch), (byte)-1, this.fly);

      if ("Edge".equals(this.fly.fireballThrowMode.getSelectedValue()) && !MoveUtil.isNearEdge((long)this.fly.fireballEdgeThreshold.getValue())) {
         return;
      }
      if (this.fly.autoJump.getValue() && mc.thePlayer.onGround && !this.fly.wasFired) {
         mc.thePlayer.jump();
      }
   }

   @Override
   public void onUpdate() {
      if (mc.thePlayer == null) {
         return;
      }
      if (mc.thePlayer.onGround) {
         BlockPos pos = new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - 1.0, mc.thePlayer.posZ);
         if (!mc.theWorld.isAirBlock(pos)) {
            this.fly.hasFirePos = true;
            this.fly.firePosX = (double)pos.getX();
            this.fly.firePosY = (double)pos.getY();
            this.fly.firePosZ = (double)pos.getZ();
         }
      }

      int slot = this.findFireballSlot();
      if (slot < 0) {
         return;
      }
      ItemStack fireBall = mc.thePlayer.inventory.mainInventory[slot];
      if ("Edge".equals(this.fly.fireballThrowMode.getSelectedValue()) && !MoveUtil.isNearEdge((long)this.fly.fireballEdgeThreshold.getValue())) {
         return;
      }
      if (this.fly.wasFired) {
         return;
      }
      if (this.actionTick == 1) {
         if (this.fly.fireballSwing.getValue()) {
            mc.thePlayer.swingItem();
         } else {
            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C0APacketAnimation());
         }
         int tries = (int)this.fly.fireballTry.getValue();
         for (int i = 0; i < tries; i++) {
            if (fireBall != null) {
               mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, fireBall);
            }
         }
         this.actionTick = 2;
         return;
      }
      if (this.actionTick == 2) {
         this.selectFireballSlot(slot);
         this.fly.wasFired = true;
         this.actionTick = 0;
         return;
      }
      if (MoveUtil.isMoving()) {
         this.actionTick = 1;
      }
   }
}