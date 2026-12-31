package net.nekoaug.commands.impl;

import net.nekoaug.NekoAug;
import net.nekoaug.commands.Command;
import net.nekoaug.modules.FeatureBase;
import net.nekoaug.modules.Module;

public class ToggleCommand extends Command {

   public void helpMessage() {
      this.sendChat("§c" + this.getCommand() + "§7 (Toggles a module)");
   }

   public ToggleCommand() {
      super("t");
   }

   public void commandAction(String[] strings, String str) {
      if (strings.length > 1) {
         for (Module module : (Iterable<Module>)(NekoAug.getInstance().getModuleManager().getModules())) {
            if (strings[1].equalsIgnoreCase(((FeatureBase)module).getName()) && !module.isHiddenInGui()) {
               module.toggle();
               StringBuilder sb2 = new StringBuilder().append("§c").append(((FeatureBase)module).getName()).append(" §7toggled ");
               String str2;
               if (module.isToggled()) {
                  str2 = "§2on";
               } else {
                  str2 = "§4off";
               }

               this.sendChat(sb2.append(str2).toString());
               return;
            }
         }
      } else {
         this.sendChat("§7" + this.getCommand() + " [§2Module§7]");
      }
   }


}
