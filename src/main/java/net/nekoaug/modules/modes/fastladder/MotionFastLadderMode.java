package net.nekoaug.modules.modes.fastladder;

import net.nekoaug.events.EventLadder;
import net.nekoaug.events.listeners.LadderListener;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.modules.movement.FastLadder;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.settings.DoubleValue;

public class MotionFastLadderMode extends FastLadderMode implements LadderListener {
   public final DoubleValue motionMotionY;
   public final DoubleValue motionTickDelay;

   public MotionFastLadderMode(FastLadder fastLadder, SettingGroup doubleValue) {
      super(fastLadder, doubleValue, "Motion");
      DoubleValue stringValue = new DoubleValue(this.parentModule, "MotionMotionY", 0.4, 0.2, 2.0, 3, this.modeSetting);
      stringValue = stringValue.named("MotionY");
      this.motionMotionY = stringValue.visibleWhen(() -> this.isSelected());
      this.motionTickDelay = new DoubleValue(this.parentModule, "MotionTickDelay", 0.0, 0.0, 20.0, 0, this.modeSetting).named("TickDelay").visibleWhen(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)15);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onLadder(EventLadder event) {
      if (((FastLadder)this.parentModule).isOnClimbable() && (double)mc.thePlayer.ticksExisted % (this.motionTickDelay.getValue() + 1.0) == 0.0) {
         event.setMotionY(this.motionMotionY.getValue());
      }
   }

}
