package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.TimeHelper;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S12PacketEntityVelocity;

public class SmoothReverseVelocityMode extends VelocityMode implements UpdateListener, PacketListener {
   public final DoubleValue smoothReverseStrength;
   private final TimeHelper velocityTimer = new TimeHelper();
   private boolean velocityInput;
   private boolean reverseHurt;

   public SmoothReverseVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "SmoothReverse");
      this.smoothReverseStrength = new DoubleValue(this.parentModule, "SmoothReverseStrength", 0.05, 0.02, 0.1, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)26);
   }

   @Override
   public void onEnable() {
      this.velocityInput = false;
      this.reverseHurt = false;
   }

   @Override
   public void onDisable() {
      if (mc.thePlayer != null) {
         mc.thePlayer.speedInAir = 0.02F;
      }
      this.velocityInput = false;
      this.reverseHurt = false;
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new SmoothReverseVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacket(EventPacket event) {
      if (!this.canApplyVelocity()) {
         return;
      }
      Packet packet = event.getPacket();
      if (packet instanceof S12PacketEntityVelocity) {
         S12PacketEntityVelocity p = (S12PacketEntityVelocity)packet;
         if (p.getEntityID() == mc.thePlayer.getEntityId()) {
            this.velocityInput = true;
            this.velocityTimer.reset();
         }
      }
   }

   @Override
   public void onUpdate2() {
      if (mc.thePlayer == null) {
         return;
      }
      if (!this.velocityInput) {
         mc.thePlayer.speedInAir = 0.02F;
         return;
      }
      if (mc.thePlayer.hurtTime > 0) {
         this.reverseHurt = true;
      }
      if (!mc.thePlayer.onGround) {
         if (this.reverseHurt) {
            mc.thePlayer.speedInAir = (float)this.smoothReverseStrength.getValue();
         }
      } else if (this.velocityTimer.reached(80.0)) {
         this.velocityInput = false;
         this.reverseHurt = false;
      }
   }
}