package net.nekoaug.modules.modes.criticals;

import java.util.function.BiFunction;
import net.minecraft.entity.EntityLivingBase;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.listeners.MotionListener;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class LegitCriticalsMode extends SkidCriticalsModeBase implements MotionListener {
   public LegitCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "Legit");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new LegitCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)1);
      this.toggleEventSubscription((byte)18);
   }

   @Override
   public void onMotion(EventMotion event) {
      this.jump++;
   }

   @Override
   public void onMotion() {
      this.jump++;
   }

   @Override
   protected void onCritAttack(EntityLivingBase entity) {
      if (mc.thePlayer.onGround && this.jump > 10) {
         mc.thePlayer.motionY = 0.41999998688698;
         this.jump = 0;
      }
   }
}
