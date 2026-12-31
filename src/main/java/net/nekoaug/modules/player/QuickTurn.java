package net.nekoaug.modules.player;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.RandomizedRangeSettings;
import net.nekoaug.events.listeners.MouseMoveListener;
import net.nekoaug.utils.rotation.RotationUtil;
import net.nekoaug.ClientManagers;
import net.nekoaug.events.EventMouseMove;
import net.nekoaug.NekoAug;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.utils.rotation.Rotation;

public class QuickTurn extends Module implements MouseMoveListener, TickListener {
   private final RandomizedRangeSettings yawOffset;
   private final RandomizedRangeSettings pitchOffset;

   public QuickTurn() {
       super("QuickTurn", "SchnellDrehung", new Color(209, 171, 59), Categorys.PLAYER);
      this.yawOffset = new RandomizedRangeSettings(this, "Yaw offset", 180.0, 180.0, -190.0, 190.0, 2);
      this.pitchOffset = new RandomizedRangeSettings(this, "pitch offset", 0.0, 0.0, -90.0, 90.0, 1);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)19);
      this.toggleEventSubscription((byte)40);
   }

   @Override
   public void onMouseMove(EventMouseMove event) {
      Rotation rotation = RotationUtil.applyGcdFix(
         NekoAug.getInstance().getYawPitchHelper().realYaw + (float)this.yawOffset.nextValue(),
         NekoAug.getInstance().getYawPitchHelper().realPitch + (float)this.pitchOffset.nextValue(),
         ClientManagers.rotationController.getPreviousRotation()
      );
      int[] ints = RotationUtil.computeMouseDeltas(rotation.yaw, rotation.pitch, ClientManagers.rotationController.getPreviousRotation().yaw, ClientManagers.rotationController.getPreviousRotation().pitch);
      event.setDeltaX(ints[0]);
      event.setDeltaY(ints[1]);
      this.setToggled(false);
   }
}
