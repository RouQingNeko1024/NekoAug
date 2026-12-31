package net.nekoaug.commands.impl;

import net.nekoaug.NekoAug;
import net.nekoaug.commands.Command;
import net.minecraft.util.ChatComponentText;

public class HelpCommand extends Command {

   public HelpCommand() {
      super("help");
   }

   public void commandAction(String[] strings, String str) {
      String str2 = "§6[§9" + NekoAug.getInstance().getName() + "§6] ";
      mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText("\n\n" + str2 + "§7Help commands:"));

      for (Command command2 : (Iterable<Command>)(NekoAug.getInstance().getCommandManager().getCommands())) {
         command2.helpMessage();
      }

   }

   public void helpMessage() {
   }

}
