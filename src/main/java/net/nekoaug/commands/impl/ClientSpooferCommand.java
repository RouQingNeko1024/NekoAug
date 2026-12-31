package net.nekoaug.commands.impl;



import net.nekoaug.ClientManagers;
import net.nekoaug.commands.Command;
import net.nekoaug.settings.TextInputSetting;
public class ClientSpooferCommand extends Command {

   public void helpMessage() {
      this.sendChat("§c" + this.getCommand() + "§7 (set a custom string for clientspoofing)");
   }

   public ClientSpooferCommand() {
      super("clientSpoofer");
   }

   public void commandAction(String[] strings, String str) {
      if (strings.length > 1) {
         ClientManagers.moduleManager.clientSpoofer.customSpoofString.setValue(str.substring(this.getCommand().length() + 1));
         this.sendChat("Set spoofer string to: §c§l\"" + ClientManagers.moduleManager.clientSpoofer.customSpoofString.getValue() + "\"");
      } else {
         this.sendChat("§7" + this.getCommand() + " [§2Custom string§7]");
      }
   }

}
