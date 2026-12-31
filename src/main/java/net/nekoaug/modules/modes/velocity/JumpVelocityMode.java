package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.settings.StringValue;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S12PacketEntityVelocity;

public class JumpVelocityMode extends VelocityMode implements UpdateListener, PacketListener {
   public final StringValue modeValue;
   public final BooleanValue extraReduction;
   public final DoubleValue extraReductionAmount;
   public final DoubleValue motionValue;
   public final BooleanValue smartFail;
   public final DoubleValue failRate;
   public final DoubleValue failJumpRate;
   private boolean doJump = true;
   private boolean failJump = false;
   private boolean skipVeloc = false;

   public JumpVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "Jump");
      this.modeValue = new StringValue(this.parentModule, "VelocityJumpMode", "Jump", new String[]{"Motion", "Jump", "Both"}, this.modeSetting);
      this.extraReduction = new BooleanValue(this.parentModule, "VelocityExtraReduction", false, this.modeSetting);
      this.extraReductionAmount = new DoubleValue(this.parentModule, "VelocityExtraReductionAmount", 1.0, 0.1, 1.0, 2, this.modeSetting);
      this.motionValue = new DoubleValue(this.parentModule, "VelocityMotion", 0.42, 0.4, 0.5, 2, this.modeSetting);
      this.smartFail = new BooleanValue(this.parentModule, "VelocitySmartFail", true, this.modeSetting);
      this.failRate = new DoubleValue(this.parentModule, "VelocityFailRate", 0.3, 0.0, 1.0, 2, this.modeSetting);
      this.failJumpRate = new DoubleValue(this.parentModule, "VelocityFailJumpRate", 0.25, 0.0, 1.0, 2, this.modeSetting);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)26);
   }

   @Override
   public void onEnable() {
      this.doJump = true;
      this.failJump = false;
      this.skipVeloc = false;
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new JumpVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      if (mc.thePlayer == null) {
         return;
      }
      if ((this.failJump || mc.thePlayer.hurtTime > 7) && mc.thePlayer.onGround) {
         if (this.failJump) {
            this.failJump = false;
         }
         if (!this.doJump) {
            this.skipVeloc = true;
         }
         if (Math.random() <= this.failRate.getValue() && this.smartFail.getValue()) {
            if (Math.random() <= this.failJumpRate.getValue()) {
               this.doJump = true;
               this.failJump = true;
            } else {
               this.doJump = false;
               this.failJump = false;
            }
         } else {
            this.doJump = true;
            this.failJump = false;
         }
         if (this.skipVeloc) {
            this.skipVeloc = false;
            return;
         }
         String mode = this.modeValue.getSelectedValue().toLowerCase();
         if (mode.equals("motion")) {
            mc.thePlayer.motionY = this.motionValue.getValue();
         } else if (mode.equals("jump")) {
            mc.thePlayer.jump();
         } else {
            mc.thePlayer.jump();
            mc.thePlayer.motionY = this.motionValue.getValue();
         }
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (!this.canApplyVelocity()) {
         return;
      }
      Packet packet = event.getPacket();
      if (packet instanceof S12PacketEntityVelocity) {
         S12PacketEntityVelocity p = (S12PacketEntityVelocity)packet;
         if (this.extraReduction.getValue()) {
            p.setMotionX((int)((double)p.getMotionX() * this.extraReductionAmount.getValue()));
            p.setMotionZ((int)((double)p.getMotionZ() * this.extraReductionAmount.getValue()));
         }
      }
   }
}