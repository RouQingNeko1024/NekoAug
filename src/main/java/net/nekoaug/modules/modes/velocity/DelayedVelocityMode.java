package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S32PacketConfirmTransaction;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.SettingGroup;

public class DelayedVelocityMode extends VelocityMode implements PacketListener, UpdateListener {
   private final DoubleValue delayValue;
   private final BooleanValue blinkValue;
   private final BooleanValue blinkOutbound;
   private final BooleanValue delayC0F;

   private boolean hasPending;
   private double pendingX;
   private double pendingY;
   private double pendingZ;
   private long applyTime;
   private int veloTick;

   public DelayedVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "Delayed");
      this.delayValue = new DoubleValue(this.parentModule, "Delayed-Delay", 300.0, 50.0, 1000.0, 0, this.modeSetting).visibleWhen(() -> this.isSelected());
      this.blinkValue = (BooleanValue)new BooleanValue(this.parentModule, "Delayed-Blink", true, this.modeSetting).withVisibility(() -> this.isSelected());
      this.blinkOutbound = (BooleanValue)new BooleanValue(this.parentModule, "Delayed-BlinkOutgoing", true, this.modeSetting).withVisibility(() -> this.isSelected());
      this.delayC0F = (BooleanValue)new BooleanValue(this.parentModule, "Delayed-DelayTransaction", true, this.modeSetting).withVisibility(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)25);
      this.toggleEventSubscription((byte)43);
   }

   @Override
   public void onEnable() {
      this.hasPending = false;
   }

   @Override
   public void onDisable() {
      this.hasPending = false;
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new DelayedVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacket(EventPacket event) {
      Object packet = event.getPacket();
      if (packet instanceof S12PacketEntityVelocity) {
         S12PacketEntityVelocity velocity = (S12PacketEntityVelocity)packet;
         if (mc.thePlayer != null && velocity.getEntityID() == mc.thePlayer.getEntityId()) {
            event.cancel();
            this.pendingX = (double)velocity.getMotionX() / 8000.0;
            this.pendingY = (double)velocity.getMotionY() / 8000.0;
            this.pendingZ = (double)velocity.getMotionZ() / 8000.0;
            this.applyTime = System.currentTimeMillis() + (long)this.delayValue.getValue();
            this.hasPending = true;
            this.veloTick = mc.thePlayer.ticksExisted;
         }
      } else if (packet instanceof S32PacketConfirmTransaction && mc.thePlayer != null && this.veloTick == mc.thePlayer.ticksExisted) {
         event.cancel();
      }
   }

   @Override
   public void onUpdate2() {
      if (this.hasPending && System.currentTimeMillis() >= this.applyTime) {
         this.hasPending = false;
         if (mc.thePlayer != null) {
            mc.thePlayer.motionX = this.pendingX;
            mc.thePlayer.motionY = this.pendingY;
            mc.thePlayer.motionZ = this.pendingZ;
         }
      }
   }
}
