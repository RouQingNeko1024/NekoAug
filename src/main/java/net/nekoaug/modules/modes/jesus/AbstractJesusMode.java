package net.nekoaug.modules.modes.jesus;

import net.nekoaug.ClientManagers;
import net.nekoaug.modules.modes.AbstractSubMode;
import net.nekoaug.modules.movement.Jesus;
import net.nekoaug.settings.SettingGroup;
import net.minecraft.block.BlockLiquid;

public abstract class AbstractJesusMode extends AbstractSubMode {

   public AbstractJesusMode(Jesus jesus, SettingGroup doubleValue, String str) {
      super(jesus, doubleValue, str);
   }

   public boolean shouldApplyJesus() {
      return !ClientManagers.moduleManager.jesus.disableatsneakJump.getValue()
         || !mc.gameSettings.keyBindSneak.isKeyDown()
            && (
               !mc.gameSettings.keyBindJump.isKeyDown()
                  || !(mc.theWorld.getBlockState(mc.thePlayer.posX, mc.thePlayer.posY + 1.0, mc.thePlayer.posZ).getBlock() instanceof BlockLiquid)
            );
   }



}
