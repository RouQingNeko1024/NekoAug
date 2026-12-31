package net.nekoaug.modules.modes.noweb;

import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.EventOrientCamera;
import net.nekoaug.events.EventWebSlowDown;
import net.nekoaug.events.listeners.MoveInputListener;
import net.nekoaug.events.listeners.OrientCameraListener;
import net.nekoaug.events.listeners.WebSlowDownListener;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.modules.movement.NoWeb;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.SettingGroup;

public class Intave3NoWebMode extends AbstractNoWebMode implements MoveInputListener, WebSlowDownListener, OrientCameraListener {
   public final BooleanValue intave3HideSneakAnimation;

   public Intave3NoWebMode(NoWeb noWeb, SettingGroup doubleValue) {
       super(noWeb, doubleValue, "Intave3");
      BooleanValue booleanValue = new BooleanValue(this.parentModule, "Intave3HideSneakAnimation", true, this.modeSetting);
      booleanValue = (BooleanValue)booleanValue.withDisplayName("HideSneakAnimation");
      this.intave3HideSneakAnimation = (BooleanValue)booleanValue.withVisibility(() -> this.isSelected());
   }

   @Override
   public void onEnable() {
      super.onEnable();
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription((byte)21);
      this.toggleEventSubscription((byte)49);
      this.toggleEventSubscription((byte)24);
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onMoveInput3(EventMoveInput event) {
      if (mc.thePlayer.isInWeb()) {
         event.setSneak(true);
      }
   }

   @Override
   public void onWebSlowDown(EventWebSlowDown event) {
      event.setKeepHorizontalMotion(true);
      event.setHorizontalFactor(1.0);
   }

   @Override
   public void onOrientCamera(EventOrientCamera event) {
      if (mc.thePlayer.isInWeb() && this.intave3HideSneakAnimation.getValue()) {
         event.setEyeHeight(1.62F);
      }
   }

}
