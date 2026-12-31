package net.nekoaug.modules.modes.longjump;

import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.LongJump;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.MoveUtil;
import java.util.function.BiFunction;

public class BoostLongJumpMode extends AbstractLongJumpMode implements UpdateListener {
   private final DoubleValue boostJumpBoost;
   private final DoubleValue boostStrafeBoost;
   private final DoubleValue boostSpeed;
   private boolean canBoost = false;
   private boolean jumped = false;

   public BoostLongJumpMode(LongJump longJump, SettingGroup settingGroup) {
      super(longJump, settingGroup, "Boost");
      this.boostJumpBoost = new DoubleValue(this.parentModule, "BoostJumpBoost", 1.3, 1.0, 5.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
      this.boostStrafeBoost = new DoubleValue(this.parentModule, "BoostStrafeBoost", 1.25, 1.0, 5.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
      this.boostSpeed = new DoubleValue(this.parentModule, "BoostSpeed", 0.4, 0.1, 5.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription((byte)43);
   }

   @Override
   public void onEnable() {
      this.canBoost = false;
      this.jumped = false;
   }

   @Override
   public void onDisable() {
      this.canBoost = false;
      this.jumped = false;
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new BoostLongJumpMode((LongJump)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      LongJump longJump = (LongJump)this.parentModule;
      if (longJump.pendingJump && mc.thePlayer.onGround) {
         longJump.pendingJump = false;
         mc.thePlayer.jump();
         MoveUtil.setSpeed2((float)this.boostSpeed.getValue());
         this.canBoost = true;
         this.jumped = true;
         return;
      }
      if (!this.jumped && mc.thePlayer.onGround) {
         this.canBoost = false;
      }
      if (this.jumped) {
         this.jumped = false;
         MoveUtil.setSpeed2((float)(MoveUtil.getSpeed() * this.boostJumpBoost.getValue()));
         return;
      }
      if (this.canBoost) {
         MoveUtil.setSpeed2((float)(MoveUtil.getSpeed() * this.boostStrafeBoost.getValue()));
      }
   }
}
