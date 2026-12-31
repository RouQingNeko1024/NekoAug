package net.nekoaug.settings.options;

import net.nekoaug.NekoAug;
import net.nekoaug.settings.ColorSetting;
import net.nekoaug.settings.SelectableOption;
import net.nekoaug.settings.SettingVisibilityCondition;
import java.awt.Color;
import net.nekoaug.modules.render.BlockESP;
import net.nekoaug.modules.render.ClickGui;
import net.nekoaug.settings.SettingGroup;

public class BlockEspBlockOption implements SelectableOption {
   public String name;
   public boolean selected;
   public ColorSetting colorSetting;
   public final BlockESP blockESP;

   private BlockEspBlockOption(BlockESP blockESP2, String str, boolean flag) {
      this.blockESP = blockESP2;
      this.name = str;
      this.selected = flag;
   }

   private void initColorSetting() {
      SettingGroup doubleValue = new SettingGroup(this.blockESP, this.name, true);
      SettingVisibilityCondition condition = () -> {
         return this.isSelected() && !BlockESP.getOneColorSetting(this.blockESP).getValue();
      };
      SettingGroup doubleValue2 = doubleValue.visibleWhen(condition);
      BlockESP blockESP2 = this.blockESP;
      String str = "Color_" + this.name;
      Color color = new Color(21, 121, 230, 65);
      this.colorSetting = new ColorSetting(blockESP2, str, color, doubleValue2);
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public boolean isSelected() {
      return this.selected;
   }

   @Override
   public void setSelected(boolean flag) {
      BlockESP.clearTrackedBlocksBridge(NekoAug.getInstance().getModuleManager().blockESP);
      this.selected = flag;
      BlockESP.setNeedsRendererReload(this.blockESP, true);
   }

   public BlockEspBlockOption(BlockESP blockESP2, String str, boolean flag, BlockEspBlockOptionSyntheticMarker marker) {
      this(blockESP2, str, flag);
   }

   public static void initOptionColorSetting(BlockEspBlockOption blockEspBlockOption) {
      blockEspBlockOption.initColorSetting();
   }

}
