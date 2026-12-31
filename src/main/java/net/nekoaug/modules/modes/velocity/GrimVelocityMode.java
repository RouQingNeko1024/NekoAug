package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.SettingGroup;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S32PacketConfirmTransaction;

public class GrimVelocityMode extends VelocityMode implements PacketListener, UpdateListener {
   private final int cancelPacket = 6;
   private final int resetPersec = 8;
   private int grimTCancel;
   private int updates;

   public GrimVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "Grim");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)26);
      this.toggleEventSubscription((byte)43);
   }

   @Override
   public void onEnable() {
      this.grimTCancel = 0;
      this.updates = 0;
   }

   @Override
   public void onDisable() {
      this.grimTCancel = 0;
      this.updates = 0;
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new GrimVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacket(EventPacket event) {
      if (mc.thePlayer == null) {
         return;
      }

      Packet packet = event.getPacket();
      if (packet instanceof S12PacketEntityVelocity && ((S12PacketEntityVelocity)packet).getEntityID() == mc.thePlayer.getEntityId()) {
         event.cancel();
         this.grimTCancel = this.cancelPacket;
      }

      if (packet instanceof S32PacketConfirmTransaction && this.grimTCancel > 0) {
         event.cancel();
         this.grimTCancel--;
      }
   }

   @Override
   public void onUpdate2() {
      this.updates++;
      if (this.resetPersec > 0) {
         if (this.updates >= 0 || this.updates >= this.resetPersec) {
            this.updates = 0;
            if (this.grimTCancel > 0) {
               this.grimTCancel--;
            }
         }
      }
   }
}
