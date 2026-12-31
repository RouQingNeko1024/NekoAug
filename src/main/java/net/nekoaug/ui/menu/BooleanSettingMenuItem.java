package net.nekoaug.ui.menu;

import net.nekoaug.ui.sidebar.BooleanSidebarItem;
import java.util.function.Supplier;
import net.nekoaug.settings.BooleanValue;

public class BooleanSettingMenuItem extends BooleanSidebarItem {

   public BooleanSettingMenuItem(String str, BooleanValue booleanValue) {
       super(str, (() -> (booleanValue).getValue()), obj -> (booleanValue).setValue((boolean)obj));
       booleanValue.getClass();
       Supplier supplier = () -> booleanValue.getValue();
       booleanValue.getClass();
       BooleanValue booleanValue3 = booleanValue;
   }
}
