package net.nekoaug.ui.menu;

import net.nekoaug.NekoAug;
import net.nekoaug.ui.TabbedMenuScreen;
import net.minecraft.client.gui.GuiScreen;

public class ClientTabContainerScreen extends TabbedMenuScreen {

   @Override
   public boolean shouldHideTab(ClientMenuTab clientMenuTab) {
      return clientMenuTab instanceof IrcMenuTab && !NekoAug.getInstance().getModuleManager().ircChat.isToggled() ? false : super.shouldHideTab(clientMenuTab);
   }

   public ClientTabContainerScreen(GuiScreen screen, int n) {
       super(NekoAug.getInstance().getClientTabManager().getTabs(), screen, n);
   }
}
