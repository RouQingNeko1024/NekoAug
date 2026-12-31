package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.EventAttackEntity;
import net.nekoaug.events.listeners.AttackEntityListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.SettingGroup;

public class AttackReduceVelocityMode extends VelocityMode implements AttackEntityListener {
   public final DoubleValue reduceAmount;

   public AttackReduceVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "AttackReduce");
      this.reduceAmount = new DoubleValue(this.parentModule, "ReduceAmount", 0.8, 0.3, 1.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)1);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new AttackReduceVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (mc.thePlayer == null || mc.thePlayer.hurtTime < 3) {
         return;
      }
      mc.thePlayer.motionX *= this.reduceAmount.getValue();
      mc.thePlayer.motionZ *= this.reduceAmount.getValue();
   }
}