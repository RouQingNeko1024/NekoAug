package net.airplus.via;

import net.nekoaug.NekoAug;
import net.nekoaug.ClientManagers;
import net.nekoaug.config.ConfigManager;
import net.nekoaug.ui.BungeeHackScreen;
import net.nekoaug.ui.menu.QuickMenuBuilder;
import net.nekoaug.ui.widgets.QuickActionsSidebar;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.StringValue;
import net.nekoaug.settings.DoubleValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.Session;

public class MultiplayerProtocolMenu {
   private static final QuickActionsSidebar SIDEBAR;

   private static String selectedAddress() {
      GuiScreen screen = Minecraft.getMinecraft().currentScreen;
      return screen instanceof net.minecraft.client.gui.GuiMultiplayer
         ? ((net.minecraft.client.gui.GuiMultiplayer)screen).selectedViaAddress() : null;
   }

   private static void pick(boolean server) {
      Minecraft mc = Minecraft.getMinecraft();
      String address = server ? selectedAddress() : null;
      if (!server || address != null) mc.displayGuiScreen(new ViaPicker(mc.currentScreen, address));
   }

   private static void cycleBansDisplayMode(StringValue booleansSetting) {
      switch (NekoAug.getInstance().getModuleManager().NekoAugServer.banStatistics.getSelectedValue()) {
         case "Icon":
            booleansSetting.setSelectedValue("Left");
            break;
         case "Left":
            booleansSetting.setSelectedValue("Right");
            break;
         case "Right":
            booleansSetting.setSelectedValue("None");
            break;
         case "None":
            booleansSetting.setSelectedValue("Icon");
      }
   }

   static {
      QuickMenuBuilder quickMenuBuilder = QuickActionsSidebar.builder();
      quickMenuBuilder.addHeader("Quick actions");
      quickMenuBuilder.addSpacer();
      Runnable runnable = () -> {
         BungeeHackScreen bungeeHackScreen = new BungeeHackScreen(Minecraft.getMinecraft().currentScreen);
         Minecraft.getMinecraft().displayGuiScreen(bungeeHackScreen);
      };
      quickMenuBuilder.addAction("Bungee Hack", runnable);
      Runnable runnable2 = () -> {
         Session session = Minecraft.getMinecraft().session;
         if (session != null) {
            GuiScreen.setClipboardString(session.getUsername());
         }
      };
      quickMenuBuilder.addAction("Copy IGN", runnable2);
      BooleanValue fastServerPining1 = NekoAug.getInstance().getModuleManager().NekoAugServer.fastServerPining1;
      quickMenuBuilder.addBooleanSetting("Fast Server Ping", fastServerPining1);
      StringValue banStatistics = NekoAug.getInstance().getModuleManager().NekoAugServer.banStatistics;
      quickMenuBuilder.addDynamicAction(() -> formatBansDisplayLabel(banStatistics), () -> cycleBansDisplayMode(banStatistics));
      quickMenuBuilder.addSpacer();
      quickMenuBuilder.addHeader("ViaVersion");
      quickMenuBuilder.addDynamicAction(() -> "全局: " + ViaUi.globalLabel(), () -> pick(false));
      quickMenuBuilder.addDynamicAction(() -> {
         String address = selectedAddress();
         return address == null ? "请先选择服务器" : "单服: " + ViaUi.label(ViaSettings.override(address));
      }, () -> pick(true));
      SIDEBAR = quickMenuBuilder.build();
   }

   public static QuickActionsSidebar getSidebar() {
      return SIDEBAR;
   }

   private static String formatBansDisplayLabel(StringValue booleansSetting) {
      return "Bans: §6" + booleansSetting.getSelectedValue();
   }

}
