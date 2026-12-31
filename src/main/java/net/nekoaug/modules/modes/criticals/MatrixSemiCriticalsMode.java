package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class MatrixSemiCriticalsMode extends SequenceCriticalsMode {
   private int attacks;

   public MatrixSemiCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "MatrixSemi");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new MatrixSemiCriticalsMode((Criticals)obj, (SettingGroup)obj2);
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
      if (this.attacks > 3) {
         this.attacks = 0;
            this.send(0.0825080378093, false);
            this.send(0.023243243674, false);
            this.send(0.0215634532004, false);
            this.send(0.00150000001304, false);
      }
   }
}
