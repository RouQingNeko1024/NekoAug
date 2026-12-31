package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.MoveUtil;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.util.ChatComponentText;

public class BlocksMcFlyMode extends SimpleFlyMode {
   private boolean isFlying = false;
   private boolean isNotUnder = false;
   private boolean isTeleported = false;
   private boolean jumped = false;

   public BlocksMcFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onDisable() {
      this.isNotUnder = false;
      this.isFlying = false;
      this.isTeleported = false;
      this.jumped = false;
   }

   @Override
   public void onUpdate() {
      if (mc.thePlayer == null || mc.theWorld == null) {
         return;
      }

      if (this.isFlying) {
         if (mc.thePlayer.onGround && this.fly.blocksMcStopOnLanding.getValue()) {
            if (this.fly.blocksMcDebug.getValue()) {
               mc.thePlayer.addChatMessage(new ChatComponentText("Ground Detected.. Stopping Fly"));
            }
            this.fly.setToggled(false);
         }

         if (!MoveUtil.isMoving() && this.fly.blocksMcStopOnNoMove.getValue()) {
            if (this.fly.blocksMcDebug.getValue()) {
               mc.thePlayer.addChatMessage(new ChatComponentText("No Movement Detected.. Stopping Fly. (Could be flagged)"));
            }
            this.fly.setToggled(false);
         }
      }

      if (this.shouldFly()) {
         if (this.isTeleported) {
            if (this.fly.blocksMcStable.getValue()) {
               mc.thePlayer.motionY = 0.0;
            }
            this.handleTimerSlow();
            this.handlePlayerFlying();
         } else if (this.fly.blocksMcDebug.getValue()) {
            mc.thePlayer.addChatMessage(new ChatComponentText("Waiting to be Teleported.. Please ensure you're below a block."));
         }
      } else {
         this.handleTeleport();
      }

      MoveUtil.strafe();
   }

   private void handleTimerSlow() {
      if (!mc.thePlayer.onGround && this.fly.blocksMcTimerSlowed.getValue()) {
         if (mc.thePlayer.ticksExisted % 7 == 0) {
            mc.getTimer().timerSpeed = 0.415F;
         } else {
            mc.getTimer().timerSpeed = 0.35F;
         }
      } else {
         mc.getTimer().timerSpeed = 1.0F;
      }
   }

   private boolean shouldFly() {
      return mc.theWorld.getCollidingBoundingBoxes(mc.thePlayer, mc.thePlayer.getEntityBoundingBox().offset(0.0, 1.0, 0.0)).isEmpty() || this.isFlying;
   }

   private void handlePlayerFlying() {
      if (mc.thePlayer.airTicks == 0) {
         if (this.isNotUnder && this.isTeleported) {
            MoveUtil.strafe((float)(this.fly.blocksMcBoostSpeed.getValue() + this.fly.blocksMcExtraSpeed.getValue()));
            mc.thePlayer.jump();
            this.isFlying = true;
            this.isNotUnder = false;
         }
      } else if (mc.thePlayer.airTicks == 1 && this.isFlying) {
         MoveUtil.strafe((float)(this.fly.blocksMcBoostSpeed.getValue()));
      }
   }

   private void handleTeleport() {
      this.isNotUnder = true;
      if (!this.isTeleported) {
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY - 0.05, mc.thePlayer.posZ, false));
         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, false));
         this.isTeleported = true;
         if (this.fly.blocksMcDebug.getValue()) {
            mc.thePlayer.addChatMessage(new ChatComponentText("Teleported.. Fly Now!"));
         }
      }
   }
}