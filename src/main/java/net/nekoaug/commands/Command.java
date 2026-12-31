package net.nekoaug.commands;

import net.nekoaug.NekoAug;
import net.nekoaug.utils.ChatUtil;
import net.nekoaug.utils.interfaces.MC;

public abstract class Command implements MC {
   public String command;

   public Command(String str) {
      this.command = str;
   }

   public void sendChat(String str) {
      ChatUtil.sendChat3(str);
   }

   public String getCommand() {
      return NekoAug.getInstance().getModuleManager().NekoAugServer.commandPrefixes.getSelectedValue() + this.command;
   }

   public abstract void helpMessage();

   public void setCommand(String str) {
      this.command = str;
   }

   public abstract void commandAction(String[] strings, String str);



}
