package net.nekoaug.modules.modes.spider;

import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.settings.SettingVisibilityCondition;
import java.util.function.BiFunction;
import net.nekoaug.modules.movement.Spider;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.settings.DoubleValue;

public class MotionSpiderMode extends AbstractSpiderMode implements TickListener {
   public final DoubleValue customMotion;
   public final DoubleValue tickDelay;

   public MotionSpiderMode(Spider spider, SettingGroup doubleValue) {
       super(spider, doubleValue, "Motion");
      this.customMotion = new DoubleValue(this.parentModule, "CustomMotion", 0.3, 0.0, 2.0, 3, this.modeSetting).visibleWhen(() -> this.isSelected());
      this.tickDelay = new DoubleValue(this.parentModule, "TickDelay", 0.0, 0.0, 20.0, 0, this.modeSetting).visibleWhen(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)40);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new MotionSpiderMode((Spider)obj, (SettingGroup)obj2);
   }

   @Override
   public void onTick2() {
      if (this.canClimbWall()) {
         if ((double)mc.thePlayer.ticksExisted % (this.tickDelay.getValue() + 1.0) == 0.0) {
            mc.thePlayer.motionY = (double)((float)this.customMotion.getValue());
         }
      }
   }

}
