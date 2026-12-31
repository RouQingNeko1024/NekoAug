package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class AacPacketCriticalsMode extends SequenceCriticalsMode {
   public AacPacketCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "AACPacket");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new AacPacketCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (this.shouldCrit()) {
      this.send(0.05250000001304, false);
      this.send(0.00150000001304, false);
      this.send(0.01400000001304, false);
      this.send(0.00150000001304, false);
      }
   }
}
