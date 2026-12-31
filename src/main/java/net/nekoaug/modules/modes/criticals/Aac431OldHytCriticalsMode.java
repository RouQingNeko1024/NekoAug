package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class Aac431OldHytCriticalsMode extends SequenceCriticalsMode {
   public Aac431OldHytCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "AAC431OldHYT");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new Aac431OldHytCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (this.shouldCrit()) {
      this.send(0.042487, false);
      this.send(0.0104649713461000007, false);
      this.send(0.0014749900000101, false);
      this.send(0.0000007451816400000, false);
      }
   }
}
