package net.nekoaug.modules.modes.speed;

import net.nekoaug.NekoAug;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.EventPacket;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.utils.math.Vec2d;
import net.nekoaug.modules.movement.Speed;

public class VulcanYPortSpeedMode extends SpeedMode {
   private boolean blockJumpInput = false;
   private int activeMoveTicks;

   public VulcanYPortSpeedMode(String str, Speed speed2) {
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
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      int activeMoveTicks2 = this.activeMoveTicks;
      this.activeMoveTicks = 0;
      if (!((double)mc.theWorld.getBlockState(mc.thePlayer.posX, mc.thePlayer.posY - 1.0, mc.thePlayer.posZ).getBlock().slipperiness > 0.601)) {
         if (!mc.thePlayer.movementInput.jump) {
            if (!((double)mc.thePlayer.fallDistance > 0.42)) {
               if (mc.thePlayer.hurtTime <= 0) {
                  float rawMoveStrafe = mc.thePlayer.movementInput.rawMoveStrafe;
                  float rawMoveForward = mc.thePlayer.movementInput.rawMoveForward;
                  if (rawMoveStrafe != 0.0F || rawMoveForward != 0.0F) {
                     this.activeMoveTicks = activeMoveTicks2 + 1;
                     if (mc.thePlayer.ticksExisted % 3 == 2) {
                        mc.thePlayer.motionY = 0.41999998688697815;
                     } else {
                        mc.thePlayer.motionY = -8.0;
                     }

                  }
               }
            }
         }
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
      if (this.activeMoveTicks >= 6) {
         if (!((double)mc.theWorld.getBlockState(mc.thePlayer.posX, mc.thePlayer.posY - 1.0, mc.thePlayer.posZ).getBlock().slipperiness > 0.601)) {
            if (mc.thePlayer.hurtTime <= 0) {
               if (!mc.thePlayer.movementInput.jump) {
                  if (!((double)mc.thePlayer.fallDistance > 0.42)) {
                     float rawMoveStrafe = mc.thePlayer.movementInput.rawMoveStrafe;
                     float rawMoveForward = mc.thePlayer.movementInput.rawMoveForward;
                     if (rawMoveStrafe != 0.0F || rawMoveForward != 0.0F) {
                        double[] doubles = MoveUtil.calculateMotion(1.0, rawMoveStrafe, rawMoveForward, NekoAug.getInstance().getYawPitchHelper().realYaw);
                        Vec2d vec2d = new Vec2d(doubles[0], doubles[1]);
                        if (vec2d.length() != 0.0) {
                           vec2d = vec2d.normalize();
                           double d = 0.0;
                           switch (mc.thePlayer.ticksExisted % 3) {
                              case 0:
                                 d = 0.54121;
                                 break;
                              case 1:
                                 d = 0.30113;
                                 break;
                              case 2:
                                 d = 0.4041;
                           }

                           vec2d = vec2d.scale(d);
                           event.setX(vec2d.x);
                           event.setZ(vec2d.y);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onSendPacket(EventPacket event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.blockJumpInput) {
         event.setJump(false);
      }
   }
}
