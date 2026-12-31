package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class Aac5PacketCriticalsMode extends SequenceCriticalsMode {
   public Aac5PacketCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "AAC5Packet");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new Aac5PacketCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (this.shouldCrit()) {
      this.send(0.0625, false);
      this.send(0.0433, false);
      this.send(0.2088, false);
      this.send(0.9963, false);
      }
   }
}
