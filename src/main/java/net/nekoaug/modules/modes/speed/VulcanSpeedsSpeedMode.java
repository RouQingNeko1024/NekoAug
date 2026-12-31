package net.nekoaug.modules.modes.speed;

import net.minecraft.client.settings.GameSettings;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class VulcanSpeedsSpeedMode extends SpeedMode {
   private boolean wasTimer = false;
   private int ticks = 0;
   private boolean jumped = false;
   private int jumpCount = 0;
   private double launchY = 0.0;

   public VulcanSpeedsSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
      this.ticks = 0;
      this.wasTimer = true;
      mc.getTimer().timerSpeed = 1.0F;
      if (mc.thePlayer != null) {
         this.launchY = mc.thePlayer.posY;
      }

      this.jumped = false;
      this.jumpCount = 0;
   }

   @Override
   public void onDisable() {
      mc.getTimer().timerSpeed = 1.0F;
      this.ticks = 0;
      this.jumped = false;
   }

   @Override
   public void onPreUpdate() {
      if (mc.thePlayer == null) {
         return;
      }

      String vulcanMode = this.speed.vulcanMode.getSelectedValue();
      if ("LowHop".equals(vulcanMode)) {
         this.ticks++;
         mc.thePlayer.jumpMovementFactor = 0.0245F;
         if (mc.thePlayer.onGround && RefSpeedUtil.moving()) {
            mc.thePlayer.jump();
            this.ticks = 0;
            RefSpeedUtil.strafe();
            if (RefSpeedUtil.horizontalSpeed() < 0.5) {
               RefSpeedUtil.strafe(0.484);
            }

            this.launchY = mc.thePlayer.posY;
         } else if (mc.thePlayer.posY > this.launchY && this.ticks <= 1) {
            mc.thePlayer.setPosition(mc.thePlayer.posX, this.launchY, mc.thePlayer.posZ);
         } else if (this.ticks == 5) {
            mc.thePlayer.motionY = -0.17;
         }

         if (RefSpeedUtil.horizontalSpeed() < 0.215) {
            RefSpeedUtil.strafe(0.215);
         }
      } else if ("Hop".equals(vulcanMode)) {
         if (this.wasTimer) {
            mc.getTimer().timerSpeed = 1.0F;
            this.wasTimer = false;
         }

         mc.thePlayer.jumpMovementFactor = Math.abs(mc.thePlayer.movementInput.moveStrafe) < 0.1F ? 0.026499F : 0.0244F;
         mc.gameSettings.keyBindJump.setPressed(GameSettings.isKeyDown(mc.gameSettings.keyBindJump));
         if (RefSpeedUtil.horizontalSpeed() < 0.215 && !mc.thePlayer.onGround) {
            RefSpeedUtil.strafe(0.215);
         }

         if (mc.thePlayer.onGround && RefSpeedUtil.moving()) {
            mc.gameSettings.keyBindJump.setPressed(false);
            mc.thePlayer.jump();
            if (!mc.thePlayer.isAirBorne) {
               return;
            }

            mc.getTimer().timerSpeed = 1.25F;
            this.wasTimer = true;
            RefSpeedUtil.strafe();
            if (RefSpeedUtil.horizontalSpeed() < 0.5) {
               RefSpeedUtil.strafe(0.4849);
            }
         } else if (!RefSpeedUtil.moving()) {
            mc.getTimer().timerSpeed = 1.0F;
            mc.thePlayer.motionX = 0.0;
            mc.thePlayer.motionZ = 0.0;
         }
      } else if ("OldGround".equals(vulcanMode)) {
         if (this.jumped) {
            mc.thePlayer.motionY = -0.1;
            mc.thePlayer.onGround = false;
            this.jumped = false;
         }

         mc.thePlayer.jumpMovementFactor = 0.025F;
         if (mc.thePlayer.onGround && RefSpeedUtil.moving()) {
            if (mc.thePlayer.isCollidedHorizontally || mc.gameSettings.keyBindJump.isPressed()) {
               if (!mc.gameSettings.keyBindJump.isPressed()) {
                  mc.thePlayer.jump();
               }

               return;
            }

            mc.thePlayer.jump();
            mc.thePlayer.motionY = 0.0;
            RefSpeedUtil.strafe(0.48 + (double)this.jumpCount * 0.001);
            this.jumpCount++;
            this.jumped = true;
         } else if (RefSpeedUtil.moving()) {
            RefSpeedUtil.strafe(0.27 + (double)this.jumpCount * 0.0018);
         }
      } else if ("YPort".equals(vulcanMode)) {
         this.ticks++;
         if (this.wasTimer) {
            mc.getTimer().timerSpeed = 1.0F;
            this.wasTimer = false;
         }

         mc.thePlayer.jumpMovementFactor = 0.0245F;
         if (!mc.thePlayer.onGround && this.ticks > 3 && mc.thePlayer.motionY > 0.0) {
            mc.thePlayer.motionY = -0.27;
         }

         mc.gameSettings.keyBindJump.setPressed(GameSettings.isKeyDown(mc.gameSettings.keyBindJump));
         if (RefSpeedUtil.horizontalSpeed() < 0.215 && !mc.thePlayer.onGround) {
            RefSpeedUtil.strafe(0.215);
         }

         if (mc.thePlayer.onGround && RefSpeedUtil.moving()) {
            this.ticks = 0;
            mc.gameSettings.keyBindJump.setPressed(false);
            mc.thePlayer.jump();
            if (!mc.thePlayer.isAirBorne) {
               return;
            }

            mc.getTimer().timerSpeed = 1.2F;
            this.wasTimer = true;
            if (RefSpeedUtil.horizontalSpeed() < 0.48) {
               RefSpeedUtil.strafe(0.48);
            } else {
               RefSpeedUtil.strafe(RefSpeedUtil.horizontalSpeed() * 0.985);
            }
         } else if (!RefSpeedUtil.moving()) {
            mc.getTimer().timerSpeed = 1.0F;
            mc.thePlayer.motionX = 0.0;
            mc.thePlayer.motionZ = 0.0;
         }
      } else if ("YPort2".equals(vulcanMode)) {
         mc.thePlayer.motionY = -0.0784000015258789;
         if (RefSpeedUtil.moving()) {
            mc.gameSettings.keyBindJump.setPressed(false);
            if (mc.thePlayer.onGround) {
               RefSpeedUtil.strafe(0.61);
            } else {
               RefSpeedUtil.strafe();
            }
         }
      } else if ("LowHop2".equals(vulcanMode)) {
         if (RefSpeedUtil.moving()) {
            if (!mc.thePlayer.onGround && mc.thePlayer.fallDistance > 1.1) {
               mc.getTimer().timerSpeed = 1.0F;
               mc.thePlayer.motionY = -0.25;
               return;
            }

            if (mc.thePlayer.onGround) {
               mc.thePlayer.jump();
               RefSpeedUtil.strafe(0.4815);
               mc.getTimer().timerSpeed = 1.263F;
            } else if (mc.thePlayer.ticksExisted % 4 == 0) {
               mc.thePlayer.motionY = mc.thePlayer.ticksExisted % 3 == 0
                  ? -0.01 / mc.thePlayer.motionY
                  : -mc.thePlayer.motionY / mc.thePlayer.posY;
               mc.getTimer().timerSpeed = 0.8985F;
            }
         }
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
      if ("OldGround".equals(this.speed.vulcanMode.getSelectedValue())) {
         if ((double)this.jumpCount >= this.speed.vulcanBoostDelay.getValue() && this.speed.vulcanGroundBoost.getValue()) {
            event.setX(event.getX() * 1.718114514191981);
            event.setZ(event.getZ() * 1.718114514191981);
            this.jumpCount = 0;
         } else if (!this.speed.vulcanGroundBoost.getValue()) {
            this.jumpCount = 4;
         }
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}
