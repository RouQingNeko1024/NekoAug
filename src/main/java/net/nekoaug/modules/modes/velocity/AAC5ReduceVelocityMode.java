package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.TimeHelper;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S12PacketEntityVelocity;

public class AAC5ReduceVelocityMode extends VelocityMode implements UpdateListener, PacketListener {
   private boolean velocityInput;
   private final TimeHelper velocityTimer = new TimeHelper();

   public AAC5ReduceVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "AAC5Reduce");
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
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new AAC5ReduceVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      if (mc.thePlayer == null) {
         return;
      }

      if (mc.thePlayer.hurtTime > 1 && this.velocityInput) {
         mc.thePlayer.motionX *= 0.81;
         mc.thePlayer.motionZ *= 0.81;
      }

      if (this.velocityInput && (mc.thePlayer.hurtTime < 5 || mc.thePlayer.onGround) && this.velocityTimer.reached(120.0)) {
         this.velocityInput = false;
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof S12PacketEntityVelocity) {
         this.velocityInput = true;
         this.velocityTimer.reset();
      }
   }
}
