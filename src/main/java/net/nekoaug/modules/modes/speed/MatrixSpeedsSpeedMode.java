package net.nekoaug.modules.modes.speed;

import net.minecraft.client.settings.GameSettings;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.EventPacket;
import net.nekoaug.modules.movement.Speed;

public class MatrixSpeedsSpeedMode extends SpeedMode {
   private double recX;
   private double recZ;
   private int noVelocityY;
   private boolean wasTimer;

   public MatrixSpeedsSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
      mc.getTimer().timerSpeed = 1.0F;
   }

   @Override
   public void onDisable() {
      String matrixSpeed = this.speed.matrixSpeed.getSelectedValue();
      if ("Matrix6.6.1".equals(matrixSpeed)) {
         mc.getTimer().timerSpeed = 1.0F;
      } else if ("Matrix6.9.2".equals(matrixSpeed)) {
         this.wasTimer = false;
         mc.getTimer().timerSpeed = 1.0F;
      }
   }

   @Override
   public void onPreUpdate() {
      if (mc.thePlayer == null) {
         return;
      }

      String matrixSpeed = this.speed.matrixSpeed.getSelectedValue();
      if ("MatrixHop2".equals(matrixSpeed)) {
         mc.gameSettings.keyBindJump.setPressed(GameSettings.isKeyDown(mc.gameSettings.keyBindJump));
         if (RefSpeedUtil.moving()) {
            if (mc.thePlayer.onGround) {
               mc.gameSettings.keyBindJump.setPressed(false);
               mc.getTimer().timerSpeed = 1.0F;
               if (this.speed.matrixGroundStrafe.getValue()) {
                  RefSpeedUtil.strafe();
               }

               mc.thePlayer.jump();
            }

            if (mc.thePlayer.motionY > 0.003) {
               mc.thePlayer.motionX *= 1.0012;
               mc.thePlayer.motionZ *= 1.0012;
               mc.getTimer().timerSpeed = 1.05F;
            }
         }
      } else if ("Matrix6.6.1".equals(matrixSpeed)) {
         if (!this.speed.matrixUsePreMotion.getValue()) {
            this.applyMatrix661();
         }
      } else if ("Matrix6.9.2".equals(matrixSpeed)) {
         if (this.wasTimer) {
            this.wasTimer = false;
            mc.getTimer().timerSpeed = 1.0F;
         }

         mc.thePlayer.motionY -= 0.00348;
         mc.thePlayer.jumpMovementFactor = 0.026F;
         mc.gameSettings.keyBindJump.setPressed(GameSettings.isKeyDown(mc.gameSettings.keyBindJump));
         if (RefSpeedUtil.moving() && mc.thePlayer.onGround) {
            mc.gameSettings.keyBindJump.setPressed(false);
            mc.getTimer().timerSpeed = 1.35F;
            this.wasTimer = true;
            mc.thePlayer.jump();
            RefSpeedUtil.strafe();
         } else if (RefSpeedUtil.horizontalSpeed() < 0.215) {
            RefSpeedUtil.strafe(0.215);
         }
      }
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (mc.thePlayer == null) {
         return;
      }

      if ("Matrix6.6.1".equals(this.speed.matrixSpeed.getSelectedValue()) && this.speed.matrixUsePreMotion.getValue()) {
         this.applyMatrix661();
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }

   @Override
   public void onReadPacket(EventPacket event) {
      if (!(event.getPacket() instanceof S12PacketEntityVelocity)) {
         return;
      }

      S12PacketEntityVelocity packet = (S12PacketEntityVelocity)event.getPacket();
      String matrixSpeed = this.speed.matrixSpeed.getSelectedValue();
      if ("Matrix6.6.1".equals(matrixSpeed)) {
         if (!this.speed.matrixVeloBoostValue.getValue()) {
            return;
         }

         if (mc.thePlayer == null || mc.theWorld.getEntityByID(packet.getEntityID()) != mc.thePlayer) {
            return;
         }

         event.cancel();
         this.recX = (double)packet.getMotionX() / 8000.0;
         this.recZ = (double)packet.getMotionZ() / 8000.0;
         double recSpeed = Math.sqrt(this.recX * this.recX + this.recZ * this.recZ);
         if (recSpeed > RefSpeedUtil.horizontalSpeed()) {
            RefSpeedUtil.strafe(recSpeed);
            mc.thePlayer.motionY = (double)packet.getMotionY() / 8000.0;
         }

         RefSpeedUtil.strafe(RefSpeedUtil.horizontalSpeed() * 1.1);
      } else if ("Matrix 6.7.0".equals(matrixSpeed)) {
         if (mc.thePlayer == null || mc.theWorld.getEntityByID(packet.getEntityID()) != mc.thePlayer) {
            return;
         }

         this.noVelocityY = 10;
      }
   }

   private void applyMatrix661() {
      mc.thePlayer.jumpMovementFactor = 0.0266F;
      if (!mc.thePlayer.onGround) {
         mc.gameSettings.keyBindJump.setPressed(GameSettings.isKeyDown(mc.gameSettings.keyBindJump));
         if (RefSpeedUtil.horizontalSpeed() < 0.217) {
            RefSpeedUtil.strafe(0.217);
            mc.thePlayer.jumpMovementFactor = 0.0269F;
         }
      }

      if (mc.thePlayer.motionY < 0.0) {
         this.timer(1.09F);
         if (mc.thePlayer.fallDistance > 1.4F) {
            this.timer(1.0F);
         }
      } else {
         this.timer(0.95F);
      }

      if (mc.thePlayer.onGround && RefSpeedUtil.moving()) {
         mc.gameSettings.keyBindJump.setPressed(false);
         this.timer(1.03F);
         mc.thePlayer.jump();
         if (mc.thePlayer.movementInput.moveStrafe <= 0.01F && mc.thePlayer.movementInput.moveStrafe >= -0.01F) {
            RefSpeedUtil.strafe(RefSpeedUtil.horizontalSpeed() * 1.0071);
         }
      } else if (!RefSpeedUtil.moving()) {
         this.timer(1.0F);
      }

      if (RefSpeedUtil.horizontalSpeed() < 0.22) {
         RefSpeedUtil.strafe();
      }
   }

   private void timer(float value) {
      if (this.speed.matrixTimerBoostValue.getValue()) {
         mc.getTimer().timerSpeed = value;
      }
   }
}
