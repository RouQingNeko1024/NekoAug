package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.SettingGroup;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S12PacketEntityVelocity;

public class HypixelVelocityMode extends VelocityMode implements PacketListener, UpdateListener {
   private int offGroundTicks;

   public HypixelVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "Hypixel");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)26);
      this.toggleEventSubscription((byte)43);
   }

   @Override
   public void onEnable() {
      this.offGroundTicks = 0;
   }

   @Override
   public void onDisable() {
      this.offGroundTicks = 0;
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new HypixelVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacket(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof S12PacketEntityVelocity) {
         event.cancel();
         if (mc.thePlayer != null && this.offGroundTicks < 5) {
            mc.thePlayer.motionY = (double)((S12PacketEntityVelocity)packet).getMotionY() / 8000.0;
         }
      }
   }

   @Override
   public void onUpdate2() {
      if (mc.thePlayer != null) {
         if (mc.thePlayer.onGround) {
            this.offGroundTicks = 0;
         } else {
            this.offGroundTicks++;
         }
      }
   }
}
