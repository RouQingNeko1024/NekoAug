package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.SettingGroup;

public class MatrixReduceVelocityMode extends VelocityMode implements UpdateListener {

   public MatrixReduceVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "MatrixReduce");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)43);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new MatrixReduceVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      if (mc.thePlayer == null) {
         return;
      }

      if (mc.thePlayer.hurtTime > 0) {
         if (mc.thePlayer.onGround) {
            if (mc.thePlayer.hurtTime <= 6) {
               mc.thePlayer.motionX *= 0.7;
               mc.thePlayer.motionZ *= 0.7;
            }

            if (mc.thePlayer.hurtTime <= 5) {
               mc.thePlayer.motionX *= 0.8;
               mc.thePlayer.motionZ *= 0.8;
            }
         } else if (mc.thePlayer.hurtTime <= 10) {
            mc.thePlayer.motionX *= 0.6;
            mc.thePlayer.motionZ *= 0.6;
         }
      }
   }
}
