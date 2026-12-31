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

public class AAC4ReduceVelocityMode extends VelocityMode implements UpdateListener, PacketListener {
   private boolean velocityInput;
   private final TimeHelper velocityTimer = new TimeHelper();

   public AAC4ReduceVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "AAC4Reduce");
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
      return (obj, obj2) -> new AAC4ReduceVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      if (mc.thePlayer == null) {
         return;
      }

      if (mc.thePlayer.hurtTime > 0 && !mc.thePlayer.onGround && this.velocityInput && this.velocityTimer.reached(80.0)) {
         mc.thePlayer.motionX *= 0.62;
         mc.thePlayer.motionZ *= 0.62;
      }

      if (this.velocityInput && (mc.thePlayer.hurtTime < 4 || mc.thePlayer.onGround) && this.velocityTimer.reached(120.0)) {
         this.velocityInput = false;
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof S12PacketEntityVelocity) {
         S12PacketEntityVelocity packet2 = (S12PacketEntityVelocity)packet;
         this.velocityInput = true;
         this.velocityTimer.reset();
         packet2.setMotionX((int)((double)packet2.getMotionX() * 0.6));
         packet2.setMotionZ((int)((double)packet2.getMotionZ() * 0.6));
      }
   }
}
