package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.SettingGroup;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S12PacketEntityVelocity;

public class CancelVelocityMode extends VelocityMode implements PacketListener {
   public final BooleanValue cancelHorizontal;
   public final BooleanValue cancelVertical;

   public CancelVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "Cancel");
      this.cancelHorizontal = (BooleanValue)new BooleanValue(this.parentModule, "CancelHorizontalVelocity", true, this.modeSetting).withVisibility(() -> this.isSelected());
      this.cancelVertical = (BooleanValue)new BooleanValue(this.parentModule, "CancelVerticalVelocity", true, this.modeSetting).withVisibility(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)26);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new CancelVelocityMode((Velocity)obj, (SettingGroup)obj2);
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
         event.cancel();
         if (!this.cancelVertical.getValue()) {
            mc.thePlayer.motionY = (double)p.getMotionY() / 8000.0;
         }
         if (!this.cancelHorizontal.getValue()) {
            mc.thePlayer.motionX = (double)p.getMotionX() / 8000.0;
            mc.thePlayer.motionZ = (double)p.getMotionZ() / 8000.0;
         }
      }
   }
}