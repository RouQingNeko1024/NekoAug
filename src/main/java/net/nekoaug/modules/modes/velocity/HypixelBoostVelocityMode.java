package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.MoveUtil;

public class HypixelBoostVelocityMode extends VelocityMode implements UpdateListener {

   public HypixelBoostVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "HypixelBoost");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)43);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new HypixelBoostVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      if (mc.thePlayer != null && mc.thePlayer.hurtTime == 8) {
         MoveUtil.strafe((float)(MoveUtil.getSpeed() * 0.7));
      }
   }
}
