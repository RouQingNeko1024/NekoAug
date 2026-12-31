package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.SettingGroup;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.server.S12PacketEntityVelocity;

public class VulcanVelocityMode extends VelocityMode implements PacketListener {
   public VulcanVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "Vulcan");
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
      return (obj, obj2) -> new VulcanVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacket(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof C0FPacketConfirmTransaction) {
         int uid = (int)((C0FPacketConfirmTransaction)packet).getUid();
         if (uid >= -31767 && uid <= -30769) {
            event.cancel();
         }
      } else if (packet instanceof S12PacketEntityVelocity && this.canApplyVelocity()) {
         S12PacketEntityVelocity p = (S12PacketEntityVelocity)packet;
         if (p.getEntityID() == mc.thePlayer.getEntityId()) {
            event.cancel();
         }
      }
   }
}