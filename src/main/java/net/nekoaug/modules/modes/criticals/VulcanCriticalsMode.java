package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class VulcanCriticalsMode extends SequenceCriticalsMode {
   private int attacks;

   public VulcanCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "Vulcan");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new VulcanCriticalsMode((Criticals)obj, (SettingGroup)obj2);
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
      if (this.attacks > 7) {
         this.attacks = 0;
            this.send(0.16477328182606651, false);
            this.send(0.08307781780646721, false);
            this.send(0.0030162615090425808, false);
      }
   }
}
