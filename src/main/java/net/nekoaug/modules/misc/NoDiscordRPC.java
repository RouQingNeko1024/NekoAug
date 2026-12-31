package net.nekoaug.modules.misc;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.discord.DiscordRpcManager;
import net.nekoaug.NekoAug;
import net.nekoaug.clickgui.ClickGuiScreen;
import net.minecraft.client.gui.GuiChat;

public class NoDiscordRPC extends Module {

   public NoDiscordRPC() {
       super("NoDiscordRPC", "KeinDiscord", new Color(180, 246, 250), Categorys.MISC);
   }

   public void onEnable() {
      if (mc.isNotInGui() || mc.currentScreen instanceof GuiChat || mc.thePlayer != null || mc.theWorld != null || mc.currentScreen instanceof ClickGuiScreen) {
         NekoAug.getInstance().getDiscordRpcManager().shutdown();
         NekoAug.getInstance().getDiscordRpcManager().start();
      }
   }

   public void onDisable() {
      if (!mc.isNotInGui() && !(mc.currentScreen instanceof GuiChat)) {
         if (mc.thePlayer == null) {
            if (mc.theWorld == null && !(mc.currentScreen instanceof ClickGuiScreen)) {
               return;
            }
         }
      }

      NekoAug.getInstance().getDiscordRpcManager().start();
      if (mc.theWorld != null) {
         if (mc.theWorld.isRemote) {
            DiscordRpcManager discordRpcManager = NekoAug.getInstance().getDiscordRpcManager();
            String str = "Ingame";
            discordRpcManager.updatePresence("Playing lonely in singleplayer", str);
         } else {
            DiscordRpcManager discordRpcManager2 = NekoAug.getInstance().getDiscordRpcManager();
            String str3 = "Cheating";
            discordRpcManager2.updatePresence("Maybe cheating on ReifenHD.net", str3);
         }
      }
   }

   public void updateEventSubscriptions() {
   }

}
