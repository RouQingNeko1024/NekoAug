package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.SettingGroup;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S12PacketEntityVelocity;

public class TickVelocityMode extends VelocityMode implements UpdateListener, PacketListener {
   public final DoubleValue tickReduction;
   public final BooleanValue resetMotionY;
   public final BooleanValue tickBypass;
   public final DoubleValue horizontal;
   public final DoubleValue vertical;
   public final DoubleValue velocityTick;
   private boolean velocityInput;
   private int velocityTickCounter;

   public TickVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "Tick");
      this.tickReduction = new DoubleValue(this.parentModule, "TickReductionAmount", 1.0, 0.0, 1.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
      this.resetMotionY = (BooleanValue)new BooleanValue(this.parentModule, "TickResetMotionY", true, this.modeSetting).withVisibility(() -> this.isSelected());
      this.tickBypass = (BooleanValue)new BooleanValue(this.parentModule, "TickBypass", true, this.modeSetting).withVisibility(() -> this.isSelected());
      this.horizontal = new DoubleValue(this.parentModule, "TickHorizontal", 0.0, -2.0, 2.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
      this.vertical = new DoubleValue(this.parentModule, "TickVertical", 0.0, -2.0, 2.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
      this.velocityTick = new DoubleValue(this.parentModule, "VelocityTick", 1.0, 0.0, 10.0, 0, this.modeSetting).visibleWhen(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)26);
   }

   @Override
   public void onEnable() {
      this.velocityInput = false;
      this.velocityTickCounter = 0;
   }

   @Override
   public void onDisable() {
      this.velocityInput = false;
      this.velocityTickCounter = 0;
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new TickVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      if (mc.thePlayer == null) {
         return;
      }
      if (this.velocityInput) {
         this.velocityTickCounter++;
      } else {
         this.velocityTickCounter = 0;
      }
      if ((double)this.velocityTickCounter > this.velocityTick.getValue()) {
         if (mc.thePlayer.motionY > 0.0 && this.resetMotionY.getValue()) {
            mc.thePlayer.motionY = 0.0;
         }
         double mul = 1.0 - this.tickReduction.getValue();
         mc.thePlayer.motionX *= mul;
         mc.thePlayer.motionZ *= mul;
         mc.thePlayer.jumpMovementFactor = this.tickBypass.getValue() ? -0.001F : 0.0F;
         this.velocityInput = false;
      }
      if (mc.thePlayer.onGround && this.velocityTickCounter > 1) {
         this.velocityInput = false;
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
         if (p.getEntityID() != mc.thePlayer.getEntityId()) {
            return;
         }
         this.velocityInput = true;
         this.velocityTickCounter = 0;
         double h = this.horizontal.getValue();
         double v = this.vertical.getValue();
         if (h == 0.0 && v == 0.0) {
            event.cancel();
         }
         p.setMotionX((int)((double)p.getMotionX() * h));
         p.setMotionY((int)((double)p.getMotionY() * v));
         p.setMotionZ((int)((double)p.getMotionZ() * h));
      }
   }
}