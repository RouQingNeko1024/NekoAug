package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class NcpPacketCriticalsMode extends SequenceCriticalsMode {
   public NcpPacketCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "NCPPacket");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new NcpPacketCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (this.shouldCrit()) {
      this.send(0.11, false);
      this.send(0.1100013579, false);
      this.send(0.0000013579, false);
      }
   }
}
