package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class BlocksMcCriticalsMode extends SequenceCriticalsMode {
   public BlocksMcCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "BlocksMC");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new BlocksMcCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (this.shouldCrit()) {
      this.send(0.001091981, true);
      this.send(0.0, false);
      }
   }
}
