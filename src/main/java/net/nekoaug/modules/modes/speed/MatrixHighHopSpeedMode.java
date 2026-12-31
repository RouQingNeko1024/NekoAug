package net.nekoaug.modules.modes.speed;

import net.minecraft.block.BlockAir;
import net.minecraft.util.BlockPos;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMove;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.utils.TimeHelper;

public class MatrixHighHopSpeedMode extends SpeedMode {
   private int index1 = 0;
   private int index2 = 0;
   private int index3 = 0;
   private int groundstate = 0;
   private boolean jumping = false;
   private boolean wasboost = false;
   private boolean lastGround = false;
   private final TimeHelper lastVeltimer = new TimeHelper();

   public MatrixHighHopSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
      this.groundstate = 0;
      this.jumping = false;
      this.index1 = 0;
      this.index2 = 0;
      this.index3 = 0;
      this.wasboost = false;
      this.lastGround = false;
      this.lastVeltimer.reset();
   }

   @Override
   public void onDisable() {
      this.jumping = false;
   }

   @Override
   public void onPreUpdate() {
      if (mc.thePlayer == null) {
         return;
      }
      this.wasboost = false;
      if (mc.thePlayer.onGround && mc.thePlayer.isCollidedVertically) {
         this.wasboost = true;
         this.index2 = 1;
         this.groundstate = 2;
         this.sJump();
         if (!mc.thePlayer.isUsingItem() && !mc.thePlayer.isSneaking()) {
            this.minSmartStrafe(0.3);
         }
      }
      if (!this.wasboost
         && mc.thePlayer.onGround
         && mc.thePlayer.motionY >= 0.0
         && (this.index2 != 1 || !this.lastGround)
         && (!mc.thePlayer.isCollidedHorizontally || this.index1 != 2 || this.getSpeed2() > 0.04)) {
         this.groundstate = 2;
         mc.thePlayer.fallDistance = 0.0F;
         this.jumping = true;
         mc.thePlayer.jump();
         if (!mc.thePlayer.isUsingItem() && !mc.thePlayer.isSneaking()) {
            this.minSmartStrafe(0.3);
         }
         this.jumping = false;
         this.index2++;
      }
      this.lastGround = mc.thePlayer.onGround;
      this.index1++;
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (mc.thePlayer == null) {
         return;
      }
      if (this.groundstate == 1) {
         mc.thePlayer.onGround = false;
         event.setOnGround(false);
         this.groundstate = 0;
      } else if (this.groundstate == 2) {
         mc.thePlayer.onGround = true;
         event.setOnGround(true);
         this.groundstate = 0;
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
      if (mc.thePlayer == null) {
         return;
      }
      if (this.isStepping()) {
         this.index1 = 0;
         return;
      }
      if (this.index1 >= 2 && this.index1 <= 16 && !this.wasboost && !mc.thePlayer.isSneaking() && !mc.thePlayer.isInWater()) {
         BlockPos pos = new BlockPos((int)mc.thePlayer.posX, (int)(mc.thePlayer.posY + 3.0), (int)mc.thePlayer.posZ);
         boolean air = mc.theWorld.getBlockState(pos).getBlock() instanceof BlockAir;
         if (!mc.thePlayer.isCollidedHorizontally && air && this.lastVeltimer.reached2(166L)) {
            double speed = this.getSpeed2();
            float direction = mc.thePlayer.rotationYaw;
            float moveDirection = this.getMoveDir();
            if (speed >= 0.2 && speed <= 0.3 && direction != -1.0F && this.yawDiff(direction, moveDirection) > 44.0F) {
               if (this.yawDiff(direction, moveDirection) > 130.0F) {
                  if (!this.isDiag()) {
                     double moveYaw = Math.toRadians((double)mc.thePlayer.rotationYaw);
                     event.setX(event.getX() - Math.sin(moveYaw) * 0.199);
                     event.setZ(event.getZ() + Math.cos(moveYaw) * 0.199);
                  }
               } else {
                  this.limit2Speed(0.199);
                  this.smartStrafe();
               }
            }
         }
         if ((mc.thePlayer.isCollidedVertically || mc.thePlayer.onGround)
            && !mc.thePlayer.isUsingItem()
            && this.lastVeltimer.reached2(3000L)
            && air) {
            event.setY(event.getY() - 0.003);
         }
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }

   @Override
   public void onJumpMove(EventMove event) {
      if (!this.jumping) {
         event.cancel();
      }
   }

   private double getSpeed2() {
      return Math.sqrt(mc.thePlayer.motionX * mc.thePlayer.motionX + mc.thePlayer.motionZ * mc.thePlayer.motionZ);
   }

   private float getMoveDir() {
      double mx = mc.thePlayer.motionX;
      double mz = mc.thePlayer.motionZ;
      if (mx == 0.0 && mz == 0.0) {
         return 0.0F;
      }
      float dir = (float)Math.toDegrees(Math.atan2(-mx, mz));
      return (dir + 360.0F) % 360.0F;
   }

   private boolean isDiag() {
      return mc.thePlayer.moveForward != 0.0F && mc.thePlayer.moveStrafing != 0.0F;
   }

   private void minSmartStrafe(double speed) {
      if (MoveUtil.isMoving()) {
         double yaw = Math.toRadians((double)mc.thePlayer.rotationYaw);
         mc.thePlayer.motionX = -Math.sin(yaw) * speed;
         mc.thePlayer.motionZ = Math.cos(yaw) * speed;
      }
   }

   private void limit2Speed(double maxSpeed) {
      double current = this.getSpeed2();
      if (current > maxSpeed) {
         double mult = maxSpeed / current;
         mc.thePlayer.motionX *= mult;
         mc.thePlayer.motionZ *= mult;
      }
   }

   private void smartStrafe() {
      if (MoveUtil.isMoving()) {
         double speed = this.getSpeed2();
         double yaw = Math.toRadians((double)mc.thePlayer.rotationYaw);
         mc.thePlayer.motionX = -Math.sin(yaw) * speed;
         mc.thePlayer.motionZ = Math.cos(yaw) * speed;
      }
   }

   private float yawDiff(float yaw1, float yaw2) {
      float diff = (yaw1 - yaw2 + 180.0F) % 360.0F - 180.0F;
      if (diff < -180.0F) {
         diff += 360.0F;
      }
      return Math.abs(diff);
   }

   private boolean isStepping() {
      return mc.thePlayer.motionY >= 0.0 && mc.thePlayer.motionY <= 0.42;
   }

   private void sJump() {
      this.jumping = true;
      mc.thePlayer.jump();
      this.jumping = false;
      this.index1 = 0;
   }
}
