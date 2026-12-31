package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.MoveUtil;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S12PacketEntityVelocity;

public class MinemenVelocityMode extends VelocityMode implements UpdateListener, PacketListener {
   private int ticks;
   private boolean lastCancel;
   private boolean canCancel;

   public MinemenVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "Minemen");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)26);
   }

   @Override
   public void onEnable() {
      this.ticks = 0;
      this.lastCancel = false;
      this.canCancel = false;
   }

   @Override
   public void onDisable() {
      this.ticks = 0;
      this.lastCancel = false;
      this.canCancel = false;
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new MinemenVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      if (mc.thePlayer == null) {
         return;
      }
      this.ticks++;
      if (this.ticks > 23) {
         this.canCancel = true;
      }
      if (this.ticks >= 2 && this.ticks <= 4 && !this.lastCancel) {
         mc.thePlayer.motionX *= 0.99;
         mc.thePlayer.motionZ *= 0.99;
      } else if (this.ticks == 5 && !this.lastCancel) {
         MoveUtil.strafe();
      }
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
         this.ticks = 0;
         if (this.canCancel) {
            event.cancel();
            this.lastCancel = true;
            this.canCancel = false;
         } else {
            mc.thePlayer.jump();
            this.lastCancel = false;
         }
      }
   }
}