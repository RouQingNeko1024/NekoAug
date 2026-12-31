package net.nekoaug.modules.modes.spider;

import net.nekoaug.modules.modes.AbstractSubMode;
import net.nekoaug.modules.movement.Spider;
import net.nekoaug.settings.SettingGroup;

public abstract class AbstractSpiderMode extends AbstractSubMode {

   public AbstractSpiderMode(Spider spider, SettingGroup doubleValue, String str) {
      super(spider, doubleValue, str);
   }

   public boolean canClimbWall() {
      return mc.thePlayer != null && mc.thePlayer.isCollidedHorizontally && !mc.thePlayer.isOnLadder() && !mc.thePlayer.isInWater() && !mc.thePlayer.isInLava();
   }



}
