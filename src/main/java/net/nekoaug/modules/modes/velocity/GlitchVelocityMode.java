package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.SettingGroup;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S12PacketEntityVelocity;

public class GlitchVelocityMode extends VelocityMode implements UpdateListener, PacketListener {
   private boolean velocityInput;

   public GlitchVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "Glitch");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)26);
   }

   @Override
   public void onEnable() {
      this.velocityInput = false;
   }

   @Override
   public void onDisable() {
      this.velocityInput = false;
      if (mc.thePlayer != null) {
         mc.thePlayer.noClip = false;
      }
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new GlitchVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      if (mc.thePlayer == null) {
         return;
      }
      mc.thePlayer.noClip = this.velocityInput;
      if (mc.thePlayer.hurtTime == 7) {
         mc.thePlayer.motionY = 0.41999998688698;
      }
      this.velocityInput = false;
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
         if (!mc.thePlayer.onGround) {
            return;
         }
         this.velocityInput = true;
         event.cancel();
      }
   }
}