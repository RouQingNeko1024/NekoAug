package net.nekoaug.modules.modes.fastladder;

import net.nekoaug.events.EventLadder;
import net.nekoaug.events.listeners.LadderListener;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.modules.movement.FastLadder;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.settings.DoubleValue;

public class VerusFastLadderMode extends FastLadderMode implements LadderListener {
   public final DoubleValue verusMotionY;

   public VerusFastLadderMode(FastLadder fastLadder, SettingGroup doubleValue) {
       super(fastLadder, doubleValue, "Verus");
      this.verusMotionY = new DoubleValue(this.parentModule, "VerusMotionY", 0.5, 0.2, 2.0, 3, this.modeSetting).named("MotionY").visibleWhen(() -> this.isSelected());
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
      if (((FastLadder)this.parentModule).isOnClimbable() && mc.thePlayer.ticksExisted % 3 != 0) {
         event.setMotionY(this.verusMotionY.getValue());
      }
   }

}
