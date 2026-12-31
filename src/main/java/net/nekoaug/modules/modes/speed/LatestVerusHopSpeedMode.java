package net.nekoaug.modules.modes.speed;

import net.minecraft.client.settings.GameSettings;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class LatestVerusHopSpeedMode extends SpeedMode {
   public LatestVerusHopSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      if (mc.thePlayer != null) {
         mc.thePlayer.speedInAir = 0.02F;
      }

      if (mc.gameSettings != null) {
         mc.gameSettings.keyBindJump.setPressed(GameSettings.isKeyDown(mc.gameSettings.keyBindJump));
      }
   }

   @Override
   public void onPreUpdate() {
      if (mc.thePlayer == null) {
         return;
      }
      if (!RefSpeedUtil.moving()) {
         return;
      }
      boolean hasPotion = RefSpeedUtil.hasSpeedPotion();
      mc.thePlayer.jumpMovementFactor = 0.02F;
      mc.thePlayer.speedInAir = hasPotion ? 0.028F : 0.02F;
      mc.gameSettings.keyBindJump.setPressed(false);
      if (mc.thePlayer.onGround) {
         mc.thePlayer.jump();
         mc.thePlayer.motionY = 0.41999998688697815;
         RefSpeedUtil.strafe(0.48);
      }
      RefSpeedUtil.strafe();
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
   }
}