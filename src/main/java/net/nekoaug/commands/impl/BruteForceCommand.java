package net.nekoaug.commands.impl;

import net.nekoaug.commands.Command;
import net.nekoaug.utils.rotation.RotationParamBruteforcer;
import java.io.IOException;

public class BruteForceCommand extends Command {
   public BruteForceCommand(long l) {
      super("bruteforce");
   }

   @Override
   public void helpMessage() {
   }

   @Override
   public void commandAction(String[] strings, String str) {

      try {
         new RotationParamBruteforcer();
      } catch (IOException e) {
         e.printStackTrace();
      }
   }
}
