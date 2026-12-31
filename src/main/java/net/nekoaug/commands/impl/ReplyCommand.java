package net.nekoaug.commands.impl;



import net.nekoaug.NekoAug;
import net.nekoaug.commands.AbstractIrcCommand;
public class ReplyCommand extends AbstractIrcCommand {

   public ReplyCommand() {
      super("r");
   }

   public void helpMessage() {
      this.sendChat("§c" + this.getCommand() + "§7 (reply to private messages from other nekoaug user)");
   }

   public void commandAction(String[] strings, String str) {
      if (!NekoAug.getInstance().getModuleManager().ircChat.isToggled()) {
         this.sendChat("Please enable the IRCChat module");
      } else if (NekoAug.getInstance().getModuleManager().ircChat.getLastWhisperPartner().isEmpty()) {
         this.sendChat("No direct message to reply");
      } else {
         if (strings.length > 1) {
            StringBuilder sb = new StringBuilder();

            for (int i = 1; i < strings.length; i++) {
               sb.append(strings[i]).append(" ");
            }

            sb.setLength(Math.max(0, sb.length() - 1));
            String lastWhisperPartner = NekoAug.getInstance().getModuleManager().ircChat.getLastWhisperPartner();
            String str4 = sb.toString();
         } else {
            this.sendChat("§7" + this.getCommand() + " [§cusername§7] [§2message§7]");
         }
      }
   }


}
