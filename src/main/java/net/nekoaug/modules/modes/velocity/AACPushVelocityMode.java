package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.ClientManagers;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.listeners.MotionListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.SettingGroup;

public class AACPushVelocityMode extends VelocityMode implements UpdateListener, MotionListener {
   private final DoubleValue aacPushXZReducerValue;
   private final BooleanValue aacPushYReducerValue;
   private boolean jump;

   public AACPushVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "AACPush");
      this.aacPushXZReducerValue = new DoubleValue(this.parentModule, "AACPushXZReducer", 2.0, 1.0, 3.0, 0, this.modeSetting).visibleWhen(() -> this.isSelected());
      this.aacPushYReducerValue = (BooleanValue)new BooleanValue(this.parentModule, "AACPushYReducer", true, this.modeSetting).withVisibility(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)18);
   }

   @Override
   public void onEnable() {
      this.jump = false;
   }

   @Override
   public void onDisable() {
      this.jump = false;
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new AACPushVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      if (mc.thePlayer == null) {
         return;
      }

      if (this.jump) {
         if (mc.thePlayer.onGround) {
            this.jump = false;
         }
      } else {
         if (mc.thePlayer.hurtTime > 0 && mc.thePlayer.motionX != 0.0 && mc.thePlayer.motionZ != 0.0) {
            mc.thePlayer.onGround = true;
         }

         if (mc.thePlayer.hurtResistantTime > 0
            && this.aacPushYReducerValue.getValue()
            && !ClientManagers.moduleManager.speed.isToggled()) {
            mc.thePlayer.motionY -= 0.014999993;
         }
      }

      if (mc.thePlayer.hurtResistantTime >= 19) {
         double d = this.aacPushXZReducerValue.getValue();
         mc.thePlayer.motionX /= d;
         mc.thePlayer.motionZ /= d;
      }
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

      this.jump = true;
      if (!mc.thePlayer.isCollidedVertically) {
         mc.thePlayer.motionY = 0.0;
      }
   }
}
