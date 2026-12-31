package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.SettingGroup;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S12PacketEntityVelocity;

public class SimpleVelocityMode extends VelocityMode implements PacketListener {
   public final DoubleValue horizontal;
   public final DoubleValue vertical;
   public final DoubleValue chance;

   public SimpleVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "Simple");
      this.horizontal = new DoubleValue(this.parentModule, "SimpleHorizontal", 0.0, -2.0, 2.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
      this.vertical = new DoubleValue(this.parentModule, "SimpleVertical", 0.0, -2.0, 2.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
      this.chance = new DoubleValue(this.parentModule, "SimpleChance", 100.0, 0.0, 100.0, 0, this.modeSetting).visibleWhen(() -> this.isSelected());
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
      return (obj, obj2) -> new SimpleVelocityMode((Velocity)obj, (SettingGroup)obj2);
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
         if ((double)(1 + (int)(Math.random() * 99.0)) <= this.chance.getValue()) {
            double h = this.horizontal.getValue();
            double v = this.vertical.getValue();
            if (h == 0.0 && v == 0.0) {
               event.cancel();
               return;
            }
            if (h == 0.0) {
               mc.thePlayer.motionY = (double)p.getMotionY() * v / 8000.0;
               event.cancel();
               return;
            }
            p.setMotionX((int)((double)p.getMotionX() * h));
            p.setMotionY((int)((double)p.getMotionY() * v));
            p.setMotionZ((int)((double)p.getMotionZ() * h));
         }
      }
   }
}