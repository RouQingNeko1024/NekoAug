package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class Aac504CriticalsMode extends SequenceCriticalsMode {
   public Aac504CriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "AAC5.0.4");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new Aac504CriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (this.shouldCrit()) {
      this.send(0.00133545, false);
      this.send(-0.000000433, false);
      }
   }
}
