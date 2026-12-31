package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class TpHopCriticalsMode extends SequenceCriticalsMode {
   public TpHopCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "TPHop");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new TpHopCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (!this.shouldCrit()) {
         return;
      }
      this.send(0.02, false);
      this.send(0.01, false);
      mc.thePlayer.setPosition(mc.thePlayer.posX, mc.thePlayer.posY + 0.01, mc.thePlayer.posZ);
   }
}