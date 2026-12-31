package net.nekoaug.commands.impl;



import net.nekoaug.commands.Command;
import net.nekoaug.utils.ChatUtil;
public class GcCommand extends Command {

   public GcCommand() {
      super("gc");
   }

   @Override
   public void helpMessage() {
      this.sendChat("§c" + this.getCommand() + "§7 (clears your memory)");
   }

   @Override
   public void commandAction(String[] strings, String str) {
      System.gc();
      ChatUtil.sendChat3("Memory cleared.");
   }
}
