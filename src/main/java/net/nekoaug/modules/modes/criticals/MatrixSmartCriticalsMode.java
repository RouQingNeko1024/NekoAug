package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class MatrixSmartCriticalsMode extends SequenceCriticalsMode {
   private int attacks;

   public MatrixSmartCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "MatrixSmart");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new MatrixSmartCriticalsMode((Criticals)obj, (SettingGroup)obj2);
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
            this.send(0.110314, false);
            this.send(0.0200081, false);
            this.send(0.00000001300009, false);
            this.send(0.000000000022, false);
            this.send(0.0, true);
      }
   }
}
