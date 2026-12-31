package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import net.nekoaug.utils.MoveUtil;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;
import net.minecraft.stats.StatList;

public class FakeCollideCriticalsMode extends SequenceCriticalsMode {
   public FakeCollideCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "FakeCollide");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new FakeCollideCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (!this.shouldCrit()) {
         return;
      }
      double motionX;
      double motionZ;
      if (MoveUtil.isMoving()) {
         motionX = mc.thePlayer.motionX;
         motionZ = mc.thePlayer.motionZ;
      } else {
         motionX = 0.0;
         motionZ = 0.0;
      }
      mc.thePlayer.triggerAchievement(StatList.jumpStat);
      this.send(motionX / 3.0, 0.20000004768372, motionZ / 3.0, false);
      this.send(motionX / 1.5, 0.12160004615784, motionZ / 1.5, false);
   }
}