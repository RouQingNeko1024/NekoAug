package net.nekoaug.ui.sidebar;


import net.nekoaug.ui.menu.ContextMenuItem;
public class HeaderSidebarItem implements ContextMenuItem {
   private final String headerText;

   public HeaderSidebarItem(String str) {
      this.headerText = str;
   }

   @Override
   public void onClick(String str) {
   }

   @Override
   public boolean isCentered() {
      return true;
   }

   @Override
   public String getDisplayText() {
      return this.headerText;
   }
}
