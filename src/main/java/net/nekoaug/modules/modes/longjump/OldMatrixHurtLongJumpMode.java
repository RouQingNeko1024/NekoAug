package net.nekoaug.modules.modes.longjump;

import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.LongJump;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.SettingGroup;
import java.util.function.BiFunction;
import net.minecraft.network.play.server.S12PacketEntityVelocity;

public class OldMatrixHurtLongJumpMode extends AbstractLongJumpMode implements UpdateListener, PacketListener {
   private final DoubleValue boostSpeed;
   private final DoubleValue ticks;
   private boolean detected = false;
   private double motionY = 0.0;
   private int tick = 0;

   public OldMatrixHurtLongJumpMode(LongJump longJump, SettingGroup settingGroup) {
      super(longJump, settingGroup, "OldMatrixHurt");
      this.boostSpeed = new DoubleValue(this.parentModule, "OldMatrixHurtBoostSpeed", 0.2, 0.0, 5.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
      this.ticks = new DoubleValue(this.parentModule, "OldMatrixHurtTicks", 20.0, 1.0, 200.0, 0, this.modeSetting).visibleWhen(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)26);
   }

   @Override
   public void onEnable() {
      this.detected = false;
      this.motionY = 0.0;
      this.tick = 0;
   }


   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new OldMatrixHurtLongJumpMode((LongJump)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      if (!this.detected) {
         return;
      }
      double yaw = Math.toRadians((double)mc.thePlayer.rotationYaw);
      mc.thePlayer.motionY = this.motionY;
      mc.thePlayer.motionX += -(Math.sin(yaw) * this.boostSpeed.getValue());
      mc.thePlayer.motionZ += Math.cos(yaw) * this.boostSpeed.getValue();
      this.tick++;
      if ((double)this.tick >= this.ticks.getValue()) {
         this.tick = 0;
         this.detected = false;
         this.motionY = 0.0;
         this.parentModule.setToggled(false);
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof S12PacketEntityVelocity) {
         S12PacketEntityVelocity packet = (S12PacketEntityVelocity)event.getPacket();
         if (packet.getEntityID() != mc.thePlayer.getEntityId()) {
            return;
         }
         double realMotionY = (double)packet.getMotionY() / 8000.0;
         if (realMotionY > 0.2) {
            this.detected = true;
            this.motionY = realMotionY;
         }
      }
   }
}
