package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.MotionListener;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.SettingGroup;
import net.minecraft.network.Packet;

public class AACZeroVelocityMode extends VelocityMode implements UpdateListener, PacketListener, MotionListener {
   private boolean velocityInput;

   public AACZeroVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "AACZero");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)26);
      this.toggleEventSubscription((byte)18);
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
      return (obj, obj2) -> new AACZeroVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      if (mc.thePlayer == null) {
         return;
      }

      if (mc.thePlayer.hurtTime > 0) {
         if (!this.velocityInput || mc.thePlayer.onGround || mc.thePlayer.fallDistance > 2.0F) {
            return;
         }

         mc.thePlayer.addVelocity(0.0, -1.0, 0.0);
         mc.thePlayer.onGround = true;
      } else {
         this.velocityInput = false;
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      this.velocityInput = true;
   }

   @Override
   public void onMotion(EventMotion event) {
      if (mc.thePlayer == null || !mc.gameSettings.keyBindJump.isKeyDown()) {
         return;
      }

      Velocity velocity = (Velocity)this.parentModule;
      if (mc.thePlayer.isInWater()
         || mc.thePlayer.isInLava()
         || mc.thePlayer.isInWeb
         || velocity.onlyGroundVelocity.getValue() && !mc.thePlayer.onGround) {
         return;
      }

      if (velocity.onlyGroundVelocity.getValue() && !mc.thePlayer.onGround
         || velocity.onlyCombatVelocity.getValue() && mc.thePlayer.hurtTime <= 0) {
         return;
      }

      if (mc.thePlayer.hurtTime > 0) {
         mc.thePlayer.motionY = 0.0;
      }
   }
}
