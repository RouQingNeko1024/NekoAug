package net.nekoaug.modules.movement;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.ClientManagers;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;

public class NoJumpDelay extends Module implements UpdateListener {
   private final BooleanValue whileScaffold;
   private final DoubleValue chance;

   public NoJumpDelay() {
       super("NoJumpDelay", "KeineSprungVerzögerung", new Color(235, 64, 52), Categorys.MOVEMENT);
      this.whileScaffold = new BooleanValue(this, "WhileScaffold", true);
      this.chance = new DoubleValue(this, "Chance", 100.0, 0.0, 100.0, 0);
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)43);
   }

   public void onUpdate2() {
      if ((!ClientManagers.moduleManager.scaffold.isToggled() || this.whileScaffold.getValue()) && Math.random() <= this.chance.getValue() / 100.0) {
         mc.thePlayer.setJumpTicks(0);
      }
   }

}
