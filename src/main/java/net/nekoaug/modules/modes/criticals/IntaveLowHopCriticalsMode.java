package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import net.nekoaug.events.listeners.AttackEntityListener;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class IntaveLowHopCriticalsMode extends CriticalsMode implements AttackEntityListener {

   public IntaveLowHopCriticalsMode(Criticals criticals, SettingGroup doubleValue) {
      super(criticals, doubleValue, "IntaveLowHop");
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
      return (obj, obj2) -> new IntaveLowHopCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (this.shouldCrit() && mc.thePlayer.onGround && !mc.thePlayer.isBurning() && mc.thePlayer.hurtTime != 10 && mc.thePlayer.hurtTime != 9) {
         mc.thePlayer.motionY = 0.085;
      }
   }

}
