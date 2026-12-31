package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class PacketJumpCriticalsMode extends SequenceCriticalsMode {
   public PacketJumpCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "PacketJump");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new PacketJumpCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (this.shouldCrit()) {
      this.send(0.41999998688698, false);
      this.send(0.7531999805212, false);
      this.send(1.00133597911214, false);
      this.send(1.16610926093821, false);
      this.send(1.24918707874468, false);
      this.send(1.1707870772188, false);
      this.send(1.0155550727022, false);
      this.send(0.78502770378924, false);
      this.send(0.4807108763317, false);
      this.send(0.10408037809304, false);
      this.send(0.0, true);
      }
   }
}
