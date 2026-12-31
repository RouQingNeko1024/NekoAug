package net.nekoaug.commands;


import net.nekoaug.NekoAug;
import net.nekoaug.ui.menu.ClientTabContainerScreen;
public abstract class AbstractIrcCommand extends Command {

   public AbstractIrcCommand(String str) {
      super(str);
   }

   public void sendChat(String str) {
      if (mc.currentScreen instanceof ClientTabContainerScreen) {
         NekoAug.getInstance().getClientTabManager().ircMenuTab.appendMessage(str);
      } else {
         super.sendChat(str);
      }
   }



}
