package net.nekoaug.modules.player;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.EventPacket;
import net.nekoaug.settings.MultiOptionSetting;
import net.nekoaug.settings.options.NoScreenClosingScreenOption;
import net.nekoaug.clickgui.ClickGuiScreen;
import net.nekoaug.events.listeners.PacketListener;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S2EPacketCloseWindow;

public class NoScreenClosing extends Module implements PacketListener {
   private final MultiOptionSetting screensToNoClose;

   public NoScreenClosing() {
       super("NoScreenClosing", "KeinBildschirmSchließen", new Color(255, 153, 64), Categorys.PLAYER);
      this.screensToNoClose = new MultiOptionSetting(this, "ScreensToNoClose", NoScreenClosingScreenOption.values());
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)26);
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof S2EPacketCloseWindow
         && (
            mc.currentScreen instanceof GuiInventory && NoScreenClosingScreenOption.isOptionSelected(NoScreenClosingScreenOption.INVENTORY)
               || mc.currentScreen instanceof ClickGuiScreen && NoScreenClosingScreenOption.isOptionSelected(NoScreenClosingScreenOption.CLICK_GUI)
               || mc.currentScreen instanceof GuiChest && NoScreenClosingScreenOption.isOptionSelected(NoScreenClosingScreenOption.CHEST)
               || mc.currentScreen instanceof GuiChat && NoScreenClosingScreenOption.isOptionSelected(NoScreenClosingScreenOption.CHAT)
               || !(mc.currentScreen instanceof GuiInventory)
                  && !(mc.currentScreen instanceof ClickGuiScreen)
                  && !(mc.currentScreen instanceof GuiChest)
                  && !(mc.currentScreen instanceof GuiChat)
                  && NoScreenClosingScreenOption.isOptionSelected(NoScreenClosingScreenOption.OTHERS)
         )) {
         event.cancel();
      }
   }
}
