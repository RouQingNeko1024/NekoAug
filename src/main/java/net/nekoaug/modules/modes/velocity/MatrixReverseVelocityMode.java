package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.MoveUtil;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S12PacketEntityVelocity;

public class MatrixReverseVelocityMode extends VelocityMode implements PacketListener {

   public MatrixReverseVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "MatrixReverse");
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
      return (obj, obj2) -> new MatrixReverseVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacket(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof S12PacketEntityVelocity && mc.thePlayer != null) {
         S12PacketEntityVelocity packet2 = (S12PacketEntityVelocity)packet;
         mc.thePlayer.motionX = (double)packet2.getMotionX() / 8000.0;
         mc.thePlayer.motionZ = (double)packet2.getMotionZ() / 8000.0;
         MoveUtil.strafe();
      }
   }
}
