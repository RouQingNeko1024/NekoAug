package net.nekoaug.modules.render;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.NekoAug;
import net.nekoaug.settings.BooleanValue;
import org.lwjgl.opengl.Display;

public class InvisMode extends Module {
   private BooleanValue disableCustomEscapeMenu;
   private BooleanValue disableCustomMainMenu;

   public InvisMode() {
       super("InvisMode", "UnsichtbarModus", new Color(3, 252, 227), Categorys.RENDER);
      this.disableCustomEscapeMenu = new BooleanValue(this, "Disable custom escape menu", true);
      this.disableCustomMainMenu = new BooleanValue(this, "Disable custom main menu", false);
   }

   @Override
   public void onEnable() {
      Display.setTitle("Minecraft 1.8.9");
      mc.setWindowIcon(true);
   }

   @Override
   public void onDisable() {
      Display.setTitle(NekoAug.getInstance().getName() + " " + NekoAug.getInstance().getVersion());
      mc.setWindowIcon(false);
   }

   @Override
   public void updateEventSubscriptions() {
   }

   public boolean shouldDisableCustomEscapeMenu() {
      return this.disableCustomEscapeMenu.getValue();
   }

   public boolean shouldDisableCustomMainMenu() {
      return this.disableCustomMainMenu.getValue();
   }

}
