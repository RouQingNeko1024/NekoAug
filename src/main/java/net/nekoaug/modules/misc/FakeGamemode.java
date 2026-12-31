package net.nekoaug.modules.misc;

import net.minecraft.world.WorldSettings;
import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.settings.StringValue;

public class FakeGamemode extends Module implements TickListener {
   private WorldSettings.GameType previousGameType;
   private StringValue gamemode;

   public FakeGamemode() {
       super("FakeGamemode", "UnechterSpielmodus", new Color(243, 245, 152), Categorys.MISC);
      this.previousGameType = WorldSettings.GameType.SURVIVAL;
      this.gamemode = (StringValue)(new StringValue(this, "Gamemode", "Creative", new String[]{"Survival", "Creative", "Adventure", "Spectator"}))
         .markVisualOnly();
   }

   public void onEnable() {
      if (mc.playerController != null) {
         this.previousGameType = mc.playerController.getCurrentGameType();
      }
   }

   public void onDisable() {
      mc.playerController.setGameType(this.previousGameType);
   }

   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)40);
   }

   public void onTick2() {
      String selectedValue = this.gamemode.getSelectedValue();
      WorldSettings.GameType gameType;
      switch (selectedValue) {
         case "Survival":
            gameType = WorldSettings.GameType.SURVIVAL;
            break;
         case "Creative":
            gameType = WorldSettings.GameType.CREATIVE;
            break;
         case "Adventure":
            gameType = WorldSettings.GameType.ADVENTURE;
            break;
         case "Spectator":
            gameType = WorldSettings.GameType.SPECTATOR;
            break;
         default:
            gameType = mc.playerController.getCurrentGameType();
      }

      mc.playerController.setGameType(gameType);
   }

}
