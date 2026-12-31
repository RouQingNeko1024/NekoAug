package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.SettingGroup;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S12PacketEntityVelocity;

public class MatrixSimpleVelocityMode extends VelocityMode implements PacketListener {

   public MatrixSimpleVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "MatrixSimple");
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
      return (obj, obj2) -> new MatrixSimpleVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacket(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof S12PacketEntityVelocity && mc.thePlayer != null) {
         S12PacketEntityVelocity packet2 = (S12PacketEntityVelocity)packet;
         packet2.setMotionX((int)((double)packet2.getMotionX() * 0.36));
         packet2.setMotionZ((int)((double)packet2.getMotionZ() * 0.36));
         if (mc.thePlayer.onGround) {
            packet2.setMotionX((int)((double)packet2.getMotionX() * 0.9));
            packet2.setMotionZ((int)((double)packet2.getMotionZ() * 0.9));
         }
      }
   }
}
