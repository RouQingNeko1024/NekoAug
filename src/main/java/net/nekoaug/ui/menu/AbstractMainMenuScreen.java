package net.nekoaug.ui.menu;

import net.nekoaug.NekoAug;
import net.nekoaug.ClientManagers;
import net.nekoaug.ui.NekoAugGuiScreen;
import net.nekoaug.utils.audio.JavaFxAudioPlayer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

public class AbstractMainMenuScreen extends NekoAugGuiScreen {
   public final String optionsLabel;
   private static final int CORNER_PADDING = 2;
   private static final JavaFxAudioPlayer WELCOME_SOUND_PLAYER = new JavaFxAudioPlayer();
   public final String multiplayerLabel;
   public final String quitLabel;
   public final String singleplayerLabel = I18n.format("menu.singleplayer", new Object[0]);

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if (NekoAug.getInstance().firstStart) {
         if (ClientManagers.moduleManager.NekoAugServer.welcomeSound.getValue()) {
            WELCOME_SOUND_PLAYER.stop();
            WELCOME_SOUND_PLAYER.playResource("sounds/Win11.mp3", true);
         }

         NekoAug.getInstance().getTimeHelper().reset();
         NekoAug.getInstance().firstStart = false;
      }

      super.drawScreen(mouseX, mouseY, partialTicks);
      NekoAug instance = NekoAug.getInstance();
      float f;
      String str2 = "§e"
         + NekoAug.getInstance().getUsername()
         + " §7[§e"
         + NekoAug.getInstance().getUserLevel()
         + "§7]§r ["
         + NekoAug.getInstance().getUserRankColor()
         + NekoAug.getInstance().getUserRank()
         + "§r]";
      float f4 = 2.0F;
      this.drawString(str2, 2.0F, f4);
      String str3 = "Created by " + instance.getAuthors();
      f = (float)(this.width - this.getStringWidth(str3) - 2);
      this.drawString(str3, f, (float)(this.height - this.fontRendererObj.FONT_HEIGHT - 2));
      String version = instance.getVersion();
      float f8 = (float)(this.height - this.fontRendererObj.FONT_HEIGHT - 2);
      this.drawString(version, 2.0F, f8);
   }

   public AbstractMainMenuScreen() {
      this.multiplayerLabel = I18n.format("menu.multiplayer", new Object[0]);
      this.optionsLabel = I18n.format("menu.options", new Object[0]);
      this.quitLabel = I18n.format("menu.quit", new Object[0]);
   }

   public static GuiScreen createMainMenuScreen() {
      return (GuiScreen)(NekoAug.getInstance().getModuleManager().NekoAugServer.sideMainMenu.getValue() ? new SideMainMenuScreen() : new ClassicMainMenuScreen());
   }


}
