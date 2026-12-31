package net.nekoaug.modules.modes.highjump;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.listeners.MotionListener;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.utils.player.PlayerUtil;
import java.util.function.BiFunction;
import net.nekoaug.modules.movement.HighJump;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.settings.DoubleValue;

public class DamageHighJumpMode extends HighJumpMode implements MotionListener {
   public final DoubleValue damageHeight;

   public DamageHighJumpMode(HighJump highJump, SettingGroup doubleValue) {
      super(highJump, doubleValue, "Damage");
      this.damageHeight = new DoubleValue(this.parentModule, "DamageHeight", 1.0, 0.42, 5.0, 2, this.modeSetting).named("Height").visibleWhen(() -> this.isSelected());
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new DamageHighJumpMode((HighJump)obj, (SettingGroup)obj2);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      if (mc.thePlayer != null) {
         PlayerUtil.damageSelfShort();
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription((byte)18);
   }

   @Override
   public void onMotion(EventMotion event) {
      if (mc.thePlayer.onGround && mc.thePlayer.hurtTime != 0) {
         mc.thePlayer.motionY = this.damageHeight.getValue();
         this.groundTicks = 1;
      } else {
         this.groundTicks = 0;
      }
   }

}
