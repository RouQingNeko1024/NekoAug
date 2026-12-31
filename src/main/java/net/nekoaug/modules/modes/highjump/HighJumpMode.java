package net.nekoaug.modules.modes.highjump;

import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.listeners.MoveInputListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.modes.AbstractSubMode;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.modules.movement.HighJump;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.SettingGroup;

public abstract class HighJumpMode extends AbstractSubMode implements UpdateListener, MoveInputListener {
   public BooleanValue autoDisable;
   public BooleanValue activateWhileJumpKeyPressed;
   private boolean jumpActive;
   public int groundTicks;
   private boolean triggeredByJumpKey;

   public HighJumpMode(HighJump highJump, SettingGroup doubleValue, String str) {
       super(highJump, doubleValue, str);
      this.jumpActive = false;
      this.groundTicks = 0;
      BooleanValue booleanValue = new BooleanValue(highJump, "AutoDisable" + str, true, doubleValue);
      booleanValue = (BooleanValue)booleanValue.withDisplayName("AutoDisable");
      this.autoDisable = (BooleanValue)booleanValue.withVisibility(() -> this.isSelected());
      booleanValue = new BooleanValue(highJump, "ActivateWhileJumpKeyPressed" + str, false, doubleValue);
      booleanValue = (BooleanValue)booleanValue.withDisplayName("ActivateWhileJumpKeyPressed");
      this.activateWhileJumpKeyPressed = (BooleanValue)booleanValue.withVisibility(() -> this.isSelected());
   }

   @Override
   public void onEnable() {
      this.groundTicks = 0;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)21);
   }

   @Override
   public void onUpdate2() {
      this.jumpActive = true;
      if (mc.thePlayer.onGround) {
         if (this.groundTicks > 0 && this.autoDisable.getValue()) {
            ((HighJump)this.parentModule).setToggled(false);
            this.jumpActive = false;
            return;
         }

         if (this.groundTicks > 0 && this.activateWhileJumpKeyPressed.getValue()) {
            this.triggeredByJumpKey = false;
            this.onDisable();
         }

         this.groundTicks++;
      }
   }

   @Override
   public void onMoveInput3(EventMoveInput event) {
      if (event.isJump() && this.activateWhileJumpKeyPressed.getValue() && !this.triggeredByJumpKey) {
         event.setJump(false);
         this.onEnable();
         this.triggeredByJumpKey = true;
      }
   }

   public boolean isActivated() {
      return this.triggeredByJumpKey || !this.activateWhileJumpKeyPressed.getValue();
   }

   public boolean isJumpActive() {
      return this.jumpActive;
   }




}
