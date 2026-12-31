package net.nekoaug.commands.impl;


import net.nekoaug.NekoAug;
import net.nekoaug.commands.Command;
public class OnlineConfigCommand extends Command {
   @Override
   public void helpMessage() {
      NekoAug.getInstance().getClass();
   }

   public OnlineConfigCommand(long l) {
      super("onlineconfig");
   }

   @Override
   public void commandAction(String[] strings, String str) {
      NekoAug.getInstance().getClass();
   }
}
