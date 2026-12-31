package net.nekoaug.modules.modes.longjump;

import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.LongJump;
import net.nekoaug.settings.SettingGroup;
import java.util.function.BiFunction;
import net.minecraft.util.EnumFacing;

public class AACv3LongJumpMode extends AbstractLongJumpMode implements UpdateListener {
   private boolean teleported = false;

   public AACv3LongJumpMode(LongJump longJump, SettingGroup settingGroup) {
      super(longJump, settingGroup, "AACv3");
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription((byte)43);
   }

   @Override
   public void onEnable() {
      this.teleported = false;
   }


   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new AACv3LongJumpMode((LongJump)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      if (mc.thePlayer.onGround) {
         this.teleported = false;
      }
      if (mc.thePlayer.fallDistance > 0.5F && !this.teleported) {
         double value = 3.0;
         EnumFacing facing = mc.thePlayer.getHorizontalFacing();
         double x = 0.0;
         double z = 0.0;
         switch (facing) {
            case NORTH:
               z = -value;
               break;
            case EAST:
               x = value;
               break;
            case SOUTH:
               z = value;
               break;
            case WEST:
               x = -value;
            default:
         }
         mc.thePlayer.setPosition(mc.thePlayer.posX + x, mc.thePlayer.posY, mc.thePlayer.posZ + z);
         this.teleported = true;
      }
   }
}
