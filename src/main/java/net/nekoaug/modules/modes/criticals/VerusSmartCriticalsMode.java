package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class VerusSmartCriticalsMode extends SequenceCriticalsMode {
   private int attacks;

   public VerusSmartCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "VerusSmart");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new VerusSmartCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onEnable() {
      this.attacks = 0;
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (!this.shouldCrit()) {
         return;
      }
      this.attacks++;
      if (this.attacks > 4) {
         this.attacks = 0;
            this.send(0.001, true);
            this.send(0.0, false);
      }
   }
}
