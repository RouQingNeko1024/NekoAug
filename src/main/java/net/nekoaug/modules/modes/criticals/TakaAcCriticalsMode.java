package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class TakaAcCriticalsMode extends SequenceCriticalsMode {
   private int attacks;

   public TakaAcCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "TakaAC");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new TakaAcCriticalsMode((Criticals)obj, (SettingGroup)obj2);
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
            this.send(0.33319999363422365, false);
            this.send(0.24813599859094576, false);
            this.send(0.16477328182606651, false);
            this.send(0.08307781780646721, false);
      }
   }
}
