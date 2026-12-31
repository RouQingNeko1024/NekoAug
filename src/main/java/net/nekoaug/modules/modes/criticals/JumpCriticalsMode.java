package net.nekoaug.modules.modes.criticals;

import net.nekoaug.ClientManagers;
import net.nekoaug.events.EventAttackEntity;
import net.nekoaug.events.listeners.AttackEntityListener;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class JumpCriticalsMode extends CriticalsMode implements AttackEntityListener {

   public JumpCriticalsMode(Criticals criticals, SettingGroup doubleValue) {
      super(criticals, doubleValue, "Jump");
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
      return (obj, obj2) -> new JumpCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (mc.thePlayer == null) {
         return;
      }

      Criticals criticals = (Criticals)this.parentModule;
      if (mc.thePlayer.isBurning() && criticals.ignoreOnFire.getValue()) {
         return;
      }

      if (!mc.thePlayer.isSprinting() && criticals.onlyWhileSprinting.getValue()) {
         return;
      }

      if (ClientManagers.moduleManager.killAura.target != null && mc.thePlayer.onGround) {
         mc.thePlayer.jump();
      }
   }
}
