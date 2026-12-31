package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class HorizonCriticalsMode extends SequenceCriticalsMode {
   public HorizonCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "Horizon");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new HorizonCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (this.shouldCrit()) {
      this.send(0.0001, true);
      this.send(0.0, false);
      }
   }
}
