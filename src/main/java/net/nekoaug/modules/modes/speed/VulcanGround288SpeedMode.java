package net.nekoaug.modules.modes.speed;

import net.minecraft.network.play.client.C03PacketPlayer;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.EventPacket;
import net.nekoaug.modules.movement.Speed;

public class VulcanGround288SpeedMode extends SpeedMode {
   public VulcanGround288SpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
      if (mc.thePlayer == null) {
         return;
      }
      if (mc.thePlayer.isInWater() || mc.thePlayer.isInLava() || mc.thePlayer.isInWeb || mc.thePlayer.isOnLadder()) {
         return;
      }
      if (RefSpeedUtil.moving() && this.collidesBottom()) {
         boolean isAffectedBySpeed = RefSpeedUtil.hasSpeedPotion() && RefSpeedUtil.moveSpeedAmplifier() > 0;
         boolean isMovingSideways = mc.thePlayer.moveStrafing != 0.0F;
         float strafe = isAffectedBySpeed ? 0.59F : (isMovingSideways ? 0.41F : 0.42F);
         RefSpeedUtil.strafe((double)strafe);
         mc.thePlayer.motionY = 0.005;
      }
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      event.setJump(false);
   }

   @Override
   public void onSendPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer && this.collidesBottom()) {
         C03PacketPlayer packet = (C03PacketPlayer)event.getPacket();
         packet.setPositionY(packet.getPositionY() + 0.005);
      }
   }

   private boolean collidesBottom() {
      if (mc.theWorld == null || mc.thePlayer == null) {
         return false;
      }
      return !mc.theWorld.getCollidingBoundingBoxes(
            mc.thePlayer, mc.thePlayer.getEntityBoundingBox().offset(0.0, -0.005, 0.0)
         ).isEmpty();
   }
}