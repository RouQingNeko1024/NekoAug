package net.nekoaug.commands.impl;

import net.nekoaug.NekoAug;
import net.nekoaug.commands.Command;
import net.nekoaug.modules.Module;

public class ResetBindsCommand extends Command {

   public void commandAction(String[] strings, String str) {

      for (Module module : (Iterable<Module>)(NekoAug.getInstance().getModuleManager().getModules())) {
         module.setKeyCode((byte)0);
      }

      this.sendChat("§cAll module binds were reset");
   }

   public ResetBindsCommand() {
      super("resetbinds");
   }

   public void helpMessage() {
      this.sendChat("§c" + this.getCommand() + "§7 (resets all module binds)");
   }

}
