package net.nekoaug.modules.modes.criticals;

import java.util.function.BiFunction;
import net.minecraft.entity.EntityLivingBase;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class RenderCriticalsMode extends SkidCriticalsModeBase {
   public RenderCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "Render");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new RenderCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)1);
   }

   @Override
   protected void onCritAttack(EntityLivingBase entity) {
      mc.thePlayer.onCriticalHit(entity);
   }
}
