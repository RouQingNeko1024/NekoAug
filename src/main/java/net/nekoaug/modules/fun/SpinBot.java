package net.nekoaug.modules.fun;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.listeners.ClickListener;
import net.nekoaug.settings.RandomizedRangeSettings;
import net.nekoaug.events.EventMove;
import net.nekoaug.utils.rotation.RotationUtil;
import net.nekoaug.ClientManagers;
import net.nekoaug.events.listeners.MotionListener;
import net.nekoaug.events.EventClick;
import net.nekoaug.utils.input.MouseInputUtil;
import net.nekoaug.settings.MultiOptionSetting;
import net.nekoaug.utils.rotation.MoveFixMode;
import net.nekoaug.events.listeners.MoveListener;
import net.nekoaug.utils.world.BlockUtil;
import net.nekoaug.events.listeners.MoveInputListener;
import net.nekoaug.settings.options.SpinBotStopConditionOption;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.NekoAug;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.events.EventMotion;
import net.nekoaug.utils.rotation.Rotation;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.utils.TimeHelper;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.util.MovingObjectPosition;

public class SpinBot extends Module implements MoveListener, ClickListener, TickListener, MoveInputListener, MotionListener {
   private final RandomizedRangeSettings yawSpeed;
   private final RandomizedRangeSettings pitchValue;
   private final BooleanValue serverside;
   public final BooleanValue moveFix;
   private final MultiOptionSetting stopSpinningOn;
   private final TimeHelper unusedTimer;
   private final TimeHelper resumeSpinTimer;
   private Rotation spinRotation;
   private Rotation lastRotation;
   private boolean spinning;

   public SpinBot() {
       super("SpinBot", "Drehen", new Color(50, 168, 82), Categorys.FUN);
      this.yawSpeed = (new RandomizedRangeSettings(this, "YawSpeed", 90.0, 90.0, 0.0, 180.0, 1)).withoutNotInARow();
      this.pitchValue = (new RandomizedRangeSettings(this, "PitchValue", 90.0, 90.0, -90.0, 90.0, 1)).withoutNotInARow();
      this.serverside = new BooleanValue(this, "Serverside", true);
      BooleanValue booleanValue = new BooleanValue(this, "MoveFix", false);
      BooleanValue serverside2 = this.serverside;
      this.serverside.getClass();
      BooleanValue booleanValue2 = serverside2;
      this.moveFix = (BooleanValue)booleanValue.withVisibility(() -> booleanValue2.getValue());
      MultiOptionSetting multiOptionSetting = new MultiOptionSetting(this, "StopSpinningOn", SpinBotStopConditionOption.values());
      serverside2 = this.serverside;
      this.serverside.getClass();
      BooleanValue booleanValue3 = serverside2;
      this.stopSpinningOn = multiOptionSetting.visibleWhen(() -> booleanValue3.getValue());
      this.unusedTimer = new TimeHelper();
      this.resumeSpinTimer = new TimeHelper();
      this.spinRotation = new Rotation();
      this.lastRotation = new Rotation();
   }

   @Override
   public void onEnable() {
      if (mc.thePlayer != null) {
         this.spinRotation = new Rotation(mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch);
         this.lastRotation = new Rotation(mc.thePlayer.prevRotationYaw, mc.thePlayer.prevRotationPitch);
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)28);
      this.toggleEventSubscription((byte)7);
      this.toggleEventSubscription((byte)40);
      this.toggleEventSubscription((byte)21);
      this.toggleEventSubscription((byte)18);
   }

   @Override
   public void onTick() {
      this.updateSpinState();
      if (this.spinning) {
         this.stepSpinAngles();
         this.applySpinRotation();
      }
   }

   private boolean canSpinNow() {
      if (!this.serverside.getValue()) {
         return true;
      } else {
         MovingObjectPosition hit = mc.thePlayer.rayTraceCustom(4.5, 1.0F, NekoAug.getInstance().getYawPitchHelper().realYaw, NekoAug.getInstance().getYawPitchHelper().realPitch);
         if (!SpinBotStopConditionOption.CLICK.isSelected()
            || !mc.gameSettings.keyBindUseItem.isKeyDown()
               && !mc.gameSettings.keyBindAttack.isKeyDown()
               && !MouseInputUtil.isButtonDown(0)
               && !MouseInputUtil.isButtonDown(1)) {
            if (hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
               if (SpinBotStopConditionOption.CHEST.isSelected() && mc.theWorld.getBlockState(hit.getBlockPos()).getBlock() instanceof BlockChest) {
                  return false;
               }

               if (SpinBotStopConditionOption.CRAFTER.isSelected() && mc.theWorld.getBlockState(hit.getBlockPos()).getBlock().equals(Block.getBlockById(58))) {
                  return false;
               }

               if (SpinBotStopConditionOption.FURNACE.isSelected() && mc.theWorld.getBlockState(hit.getBlockPos()).getBlock().equals(Block.getBlockById(61))) {
                  return false;
               }
            }

            return (!ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null || ClientManagers.moduleManager.killAura.noRotation.getValue())
               && !BlockUtil.isScaffoldActiveAndValid()
               && !ClientManagers.moduleManager.teleport.isToggled();
         } else {
            return false;
         }
      }
   }

   @Override
   public void onClick(EventClick event) {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (!this.moveFix.getValue() || !this.serverside.getValue()) {
         if (this.spinning) {
            this.applyMotionRotations(event);
         }
      }
   }

   @Override
   public void onMoveInput3(EventMoveInput event) {
      if (this.spinning) {
         if (this.isMoveFixEnabled() && this.serverside.getValue()) {
            event.setMoveFixMode(MoveFixMode.DEFAULT);
         }
      }
   }

   @Override
   public void onMove(EventMove event) {
      if (this.spinning) {
         if (!this.isMoveFixEnabled() && this.serverside.getValue()) {
            event.setYaw(NekoAug.getInstance().getYawPitchHelper().realYaw);
         }
      }
   }

   @Override
   public void onMove2(EventMove event) {
      if (this.spinning) {
         if (!this.isMoveFixEnabled() && this.serverside.getValue()) {
            event.setYaw(NekoAug.getInstance().getYawPitchHelper().realYaw);
         }
      }
   }

   private void updateSpinState() {
      this.spinning = false;
      if (this.canSpinNow()) {
         this.spinning = true;
      } else {
         this.resumeSpinTimer.reset();
         if (this.spinning && this.serverside.getValue()) {
            this.spinRotation = new Rotation(ClientManagers.rotationController.getPreviousRotation());
         }

         this.spinning = false;
      }
   }

   private void applySpinRotation() {
      if (this.resumeSpinTimer.reached2(1000L)) {
         Rotation lastRotation2 = this.lastRotation;
         this.spinRotation = RotationUtil.applyGcdFix(this.spinRotation, lastRotation2);
         if (this.isMoveFixEnabled() && this.serverside.getValue()) {
            Rotation spinRotation2 = this.spinRotation;
            ClientManagers.rotationController.requestRotation(spinRotation2, (byte)8, this);
         }
      }
   }

   private void stepSpinAngles() {
      if (this.resumeSpinTimer.reached2(1000L)) {
         this.spinRotation.yaw = this.spinRotation.yaw + (float)this.yawSpeed.nextValue();
         this.spinRotation.pitch = (float)this.pitchValue.nextValue();
      }
   }

   private void applyMotionRotations(EventMotion event) {
      if (this.serverside.getValue()) {
         event.setYaw(this.spinRotation.yaw);
         event.setPitch(this.spinRotation.pitch);
      }

      mc.thePlayer.rotationYawHead = this.spinRotation.yaw;
      mc.thePlayer.rotationPitchHead = this.spinRotation.pitch;
      mc.thePlayer.renderYawOffset = this.spinRotation.yaw;
   }

   private boolean isMoveFixEnabled() {
      return this.moveFix.getValue();
   }

}
