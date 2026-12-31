package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventMove;
import net.nekoaug.events.EventPacket;
import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.MoveUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.util.ChatComponentText;

public class BlocksMc2FlyMode extends SimpleFlyMode {
   private boolean isFlying = false;
   private boolean isNotUnder = false;
   private boolean isBlinked = false;
   private boolean jumped = false;
   private final List packets = new ArrayList();

   public BlocksMc2FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onDisable() {
      this.isNotUnder = false;
      this.isFlying = false;
      this.jumped = false;
      this.isBlinked = false;
      if (mc.thePlayer != null) {
         this.packets.clear();
      }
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
         if (this.isBlinked) {
            if (this.fly.blocksMcStable.getValue()) {
               mc.thePlayer.motionY = 0.0;
            }
            this.handleTimerSlow();
            this.handlePlayerFlying();
         } else if (mc.thePlayer.onGround) {
            MoveUtil.strafe();
         }
      } else if (this.fly.blocksMcDebug.getValue()) {
         mc.thePlayer.addChatMessage(new ChatComponentText("Pls stand under a block"));
      }
   }

   private void handleTimerSlow() {
      if (!mc.thePlayer.onGround && this.fly.blocksMcTimerSlowed.getValue()) {
         if (mc.thePlayer.ticksExisted % 4 == 0) {
            mc.getTimer().timerSpeed = 0.45F;
         } else {
            mc.getTimer().timerSpeed = 0.4F;
         }
      } else {
         mc.getTimer().timerSpeed = 1.0F;
      }
   }

   private boolean shouldFly() {
      return mc.theWorld.getCollidingBoundingBoxes(mc.thePlayer, mc.thePlayer.getEntityBoundingBox().offset(0.0, 0.5, 0.0)).isEmpty() || this.isFlying;
   }

   private void handlePlayerFlying() {
      if (mc.thePlayer.airTicks == 0) {
         if (this.isNotUnder) {
            MoveUtil.strafe((float)(this.fly.blocksMcBoostSpeed.getValue() + this.fly.blocksMcExtraSpeed.getValue()));
            mc.thePlayer.jump();
            this.isFlying = true;
            this.isNotUnder = false;
         }
      } else if (mc.thePlayer.airTicks == 1 && this.isFlying) {
         MoveUtil.strafe((float)(this.fly.blocksMcBoostSpeed.getValue()));
      }
   }

   @Override
   public void onSendPacket(EventPacket event) {
      if (mc.thePlayer == null || mc.theWorld == null || mc.thePlayer.isDead) {
         return;
      }
      if (!this.isBlinked) {
         this.isNotUnder = true;
         this.isBlinked = true;
         if (this.fly.blocksMcDebug.getValue()) {
            mc.thePlayer.addChatMessage(new ChatComponentText("blinked.. fly now!"));
         }
         for (int i = 0; i < this.packets.size(); i++) {
            mc.thePlayer.sendQueue.addToSendQueueUnchecked((Packet)this.packets.get(i));
         }
         this.packets.clear();
      }
   }

   @Override
   public void onReadPacket(EventPacket event) {
      if (mc.thePlayer == null || mc.theWorld == null || mc.thePlayer.isDead) {
         return;
      }
      if (!this.isBlinked) {
         this.isNotUnder = true;
         this.isBlinked = true;
         if (mc.thePlayer.ticksExisted > 10) {
            event.cancel();
            this.packets.add(event.getPacket());
         }
      }
   }

   @Override
   public void onPostMotion() {
      if (mc.thePlayer.isDead || mc.thePlayer.ticksExisted <= 10) {
         this.packets.clear();
      }
      for (int i = 0; i < this.packets.size(); i++) {
         mc.thePlayer.sendQueue.addToSendQueueUnchecked((Packet)this.packets.get(i));
      }
      this.packets.clear();
   }
}