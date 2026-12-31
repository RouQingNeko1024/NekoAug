package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class NcpMotionCriticalsMode extends SequenceCriticalsMode {
   public NcpMotionCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "NCPMotion");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new NcpMotionCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (this.shouldCrit()) {
      this.send(0.42, false);
      this.send(0.222, false);
      this.send(0.0, true);
      }
   }
}
