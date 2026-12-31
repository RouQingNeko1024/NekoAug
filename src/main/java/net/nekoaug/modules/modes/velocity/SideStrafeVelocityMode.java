package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.nekoaug.events.EventMove;
import net.nekoaug.events.listeners.MoveListener;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.EventPacket;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.SettingGroup;

public class SideStrafeVelocityMode extends VelocityMode implements MoveListener, PacketListener {
   public final BooleanValue legitStrafe;
   public final BooleanValue legitFace;
   private BlockPos pos;

   public SideStrafeVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "SideStrafe");
      this.legitStrafe = (BooleanValue)new BooleanValue(this.parentModule, "SideStrafeStrafe", false, this.modeSetting).withVisibility(() -> this.isSelected());
      this.legitFace = (BooleanValue)new BooleanValue(this.parentModule, "SideStrafeFace", true, this.modeSetting).withVisibility(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)26);
      this.toggleEventSubscription((byte)28);
   }

   @Override
   public void onEnable() {
      this.pos = null;
   }

   @Override
   public void onDisable() {
      this.pos = null;
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new SideStrafeVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacket(EventPacket event) {
      if (mc.thePlayer == null) {
         return;
      }
      this.pos = new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
   }

   @Override
   public void onMove(EventMove event) {
   }

   @Override
   public void onMove2(EventMove event) {
      if (!this.canApplyVelocity() || mc.thePlayer == null || this.pos == null || mc.thePlayer.hurtTime <= 0) {
         return;
      }
      double dx = (double)this.pos.getX() + 0.5 - mc.thePlayer.posX;
      double dz = (double)this.pos.getZ() + 0.5 - mc.thePlayer.posZ;
      float yaw = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
      if (this.legitFace.getValue()) {
         mc.thePlayer.rotationYaw = yaw;
      }
      if (this.legitStrafe.getValue()) {
         double speed = Math.sqrt(mc.thePlayer.motionX * mc.thePlayer.motionX + mc.thePlayer.motionZ * mc.thePlayer.motionZ);
         double rad = Math.toRadians(yaw);
         mc.thePlayer.motionX = -Math.sin(rad) * speed;
         mc.thePlayer.motionZ = Math.cos(rad) * speed;
      } else {
         float strafe = event.getStrafe();
         float forward = event.getForward();
         float friction = event.getFriction();
         float f = strafe * strafe + forward * forward;
         if (f >= 1.0E-4F) {
            f = MathHelper.sqrt_float(f);
            if (f < 1.0F) {
               f = 1.0F;
            }
            f = friction / f;
            strafe *= f;
            forward *= f;
            float sin = MathHelper.sin((float)(yaw * Math.PI / 180.0));
            float cos = MathHelper.cos((float)(yaw * Math.PI / 180.0));
            mc.thePlayer.motionX += strafe * cos - forward * sin;
            mc.thePlayer.motionZ += forward * cos + strafe * sin;
         }
      }
   }
}