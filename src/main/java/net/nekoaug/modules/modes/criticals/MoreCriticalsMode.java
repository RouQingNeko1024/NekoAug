package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class MoreCriticalsMode extends SequenceCriticalsMode {
   public MoreCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "More");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new MoreCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (this.shouldCrit()) {
      this.send(0.00000000001, false);
      this.send(0.0, false);
      }
   }
}
