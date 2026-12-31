package net.nekoaug.modules.modes.speed;

import net.minecraft.client.settings.GameSettings;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class VerusSpeedsSpeedMode extends SpeedMode {
   private boolean firstHop = false;
   private int ticks = 0;
   private boolean bypass = false;
   private boolean isInAir = false;

   public VerusSpeedsSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
      this.bypass = false;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
      if (mc.thePlayer == null) {
         return;
      }

      String verusSpeed = this.speed.verusSpeed.getSelectedValue();
      if ("OldHop".equals(verusSpeed)) {
         if (RefSpeedUtil.moving()) {
            mc.gameSettings.keyBindJump.setPressed(false);
            if (mc.thePlayer.onGround) {
               mc.thePlayer.jump();
               RefSpeedUtil.strafe(0.48);
            }

            RefSpeedUtil.strafe();
         }
      } else if ("YPort2".equals(verusSpeed)) {
         mc.thePlayer.motionY = -0.0784000015258789;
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

      String verusSpeed = this.speed.verusSpeed.getSelectedValue();
      if ("Ground".equals(verusSpeed)) {
         if (mc.thePlayer.onGround) {
            if (mc.thePlayer.ticksExisted % 12 == 0) {
               this.firstHop = false;
               RefSpeedUtil.strafe(0.69);
               mc.thePlayer.jump();
               mc.thePlayer.motionY = 0.0;
               RefSpeedUtil.strafe(0.69);
               mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + 0.42, mc.thePlayer.posZ, false));
               RefSpeedUtil.strafe(0.41);
               mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, false));
            } else if (!this.firstHop) {
               RefSpeedUtil.strafe(1.01);
            }
         }
      } else if ("Float".equals(verusSpeed)) {
         this.ticks++;
         if (!GameSettings.isKeyDown(mc.gameSettings.keyBindJump)) {
            if (mc.thePlayer.onGround) {
               this.ticks = 0;
               RefSpeedUtil.strafe(0.44);
               mc.thePlayer.motionY = 0.42;
               mc.getTimer().timerSpeed = 2.1F;
               this.isInAir = true;
            } else if (this.isInAir) {
               if (this.ticks >= 10) {
                  this.bypass = true;
                  RefSpeedUtil.strafe(0.2865);
                  this.isInAir = false;
               }

               if (this.bypass) {
                  if (this.ticks <= 1) {
                     RefSpeedUtil.strafe(0.45);
                  }

                  if (this.ticks >= 2) {
                     RefSpeedUtil.strafe(0.69 - (double)(this.ticks - 2) * 0.019);
                  }
               }

               mc.thePlayer.motionY = 0.0;
               mc.getTimer().timerSpeed = 0.9F;
               mc.thePlayer.onGround = true;
            }
         }
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
      if (mc.thePlayer == null) {
         return;
      }

      String verusSpeed = this.speed.verusSpeed.getSelectedValue();
      if ("YPort".equals(verusSpeed)) {
         if (RefSpeedUtil.moving()) {
            mc.gameSettings.keyBindJump.setPressed(false);
            if (mc.thePlayer.onGround) {
               mc.thePlayer.jump();
               mc.thePlayer.motionY = 0.0;
               RefSpeedUtil.strafe(this.speed.verusYPortspeedValue.getValue());
               event.setY(0.41999998688698);
            } else {
               RefSpeedUtil.strafe();
            }
         }
      } else if ("YPort2".equals(verusSpeed)) {
         if (RefSpeedUtil.moving()) {
            mc.gameSettings.keyBindJump.setPressed(false);
            if (mc.thePlayer.onGround) {
               RefSpeedUtil.strafe(this.speed.verusYPort2speedValue.getValue());
               event.setY(0.41999998688698);
            } else {
               RefSpeedUtil.strafe();
            }
         }
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}
