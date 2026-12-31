package net.nekoaug.modules.modes.speed;

import net.nekoaug.ClientManagers;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.utils.input.KeyboardInputUtil;
import net.nekoaug.utils.rotation.MoveFixMode;
import net.nekoaug.utils.rotation.RotationController;
import net.nekoaug.utils.rotation.RotationUtil;
import net.nekoaug.modules.movement.Speed;

public class FortyFiveDegreeSpeedMode extends SpeedMode {
   private boolean yawOffsetApplied = false;

   public FortyFiveDegreeSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
      this.yawOffsetApplied = false;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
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
      if (this.yawOffsetApplied && this.shouldActivate()) {
         event.setMoveFixMode(MoveFixMode.DEFAULT);
         event.setPreventInstantReverse(false);
         if (ClientManagers.moduleManager.speed.autoJump.getValue()) {
            event.setJump(true);
         }
      }
   }

   @Override
   public void onEarlyTick() {
      this.yawOffsetApplied = false;
      if (this.shouldActivate()) {
         int forwardAxis = KeyboardInputUtil.getForwardAxis();
         int strafeAxis = KeyboardInputUtil.getStrafeAxis();
         boolean isOmnidirectional = this.isOmnidirectional();
         float f;
         if (isOmnidirectional) {
            f = (float)Math.toDegrees(MoveUtil.getDirection((float)forwardAxis, (float)strafeAxis, mc.thePlayer.rotationYaw));
         } else {
            f = mc.thePlayer.rotationYaw;
         }

         if (mc.thePlayer.onGround
            && (
               ClientManagers.moduleManager.speed.autoJump.getValue()
                  || KeyboardInputUtil.isValidKeyCode(mc.gameSettings.keyBindJump.getKeyCode()) && KeyboardInputUtil.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode())
            )) {
            ClientManagers.rotationController.requestYaw(ClientManagers.moduleManager.speed.mouseSensi.getValue() ? RotationUtil.applyYawGcd(f, ClientManagers.rotationController.getPreviousRotation().yaw) : f, (byte)10, ClientManagers.moduleManager.speed);
         } else {
            int n;
            if (isOmnidirectional) {
               n = 1;
            } else {
               n = this.getStrafeSign();
            }

            float f4 = f - (float)(45 * n);
            ClientManagers.rotationController.requestYaw(ClientManagers.moduleManager.speed.mouseSensi.getValue() ? RotationUtil.applyYawGcd(f4, ClientManagers.rotationController.getPreviousRotation().yaw) : f4, (byte)10, ClientManagers.moduleManager.speed);
         }

         this.yawOffsetApplied = true;
      }
   }

   private boolean shouldActivate() {
      return mc.isNotInGui() && (MoveUtil.isMoving() || !ClientManagers.moduleManager.speed.onlyWhileMove.getValue());
   }

   private int getStrafeSign() {
      int strafeAxis = KeyboardInputUtil.getStrafeAxis();
      return strafeAxis != 0 ? strafeAxis : 1;
   }

   private boolean isOmnidirectional() {
      return ClientManagers.moduleManager.speed.allDirectionSprint.getValue();
   }
}
