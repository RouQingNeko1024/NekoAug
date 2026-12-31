package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class NcpLatestCriticalsMode extends SequenceCriticalsMode {
   private int attacks;

   public NcpLatestCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "NCPLatest");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new NcpLatestCriticalsMode((Criticals)obj, (SettingGroup)obj2);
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
      if (this.attacks >= 5) {
         this.attacks = 0;
            this.send(0.00001058293536, false);
            this.send(0.00000916580235, false);
            this.send(0.00000010371854, false);
      }
   }
}
