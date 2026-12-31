package net.nekoaug.modules.render;

import java.awt.Color;
import java.util.Comparator;
import java.util.concurrent.CompletableFuture;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.BlurShadowSettings;
import net.nekoaug.font.CustomFontUtil;
import net.nekoaug.ClientManagers;
import net.nekoaug.settings.ColorSetting;
import net.nekoaug.settings.SettingNameManager;
import net.nekoaug.events.listeners.DownloadTerrainListener;
import net.nekoaug.config.ConfigManager;
import net.nekoaug.NekoAug;
import net.nekoaug.clickgui.ClickGuiScreen;
import net.nekoaug.settings.SettingChangeListener;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.settings.SettingDescriptionManager;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.StringValue;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.settings.DoubleValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;

public class ClickGui extends Module implements DownloadTerrainListener, TickListener {
   public final StringValue sorting;
   public BooleanValue germanMode;
   public final BooleanValue openInInventory;
   public final BlurShadowSettings clickGui;
   public final BooleanValue outline;
   public final DoubleValue alpha;
   public final DoubleValue dynamicKeyTime;
   public final StringValue descriptions;
   public final StringValue settingNames;
   public final BooleanValue moduleDescriptions;
   public final BooleanValue settingDescriptions;
   public final SettingGroup colors;
   public final ColorSetting backgroundColor;
   public final ColorSetting outlineColor;
   public final ColorSetting headerColor;
   public final ColorSetting textColor;
   public final ColorSetting hoverTextColor;
   public final ColorSetting enabledColor;
   public final ColorSetting disabledColor;

   public ClickGui() {
       super("ClickGui", "KlickbareGrafischeBenutzeroberfläche", Color.BLACK, Categorys.RENDER);
      StringValue booleansSetting = new StringValue(this, "Sorting", "Alphabet", new String[]{"Random", "Length", "Alphabet"});
      SettingChangeListener listener = () -> this.sortCategoryModules();
      this.sorting = (StringValue)booleansSetting.withChangeListener(listener);
      BooleanValue booleanValue = new BooleanValue(this, "GermanMode", false);
      listener = () -> {

         for (Module module : (Iterable<Module>)(ClientManagers.moduleManager.getModules())) {
            module.setName(this.germanMode.getValue() ? module.getGermanName() : module.getName());
         }
      };
      this.germanMode = (BooleanValue)booleanValue.withChangeListener(listener);
      this.openInInventory = new BooleanValue(this, "OpenInInventory", true);
      this.clickGui = new BlurShadowSettings(this, "ClickGui").withCustomShadowColor(Color.black);
      this.outline = new BooleanValue(this, "Outline", true);
      this.alpha = new DoubleValue(this, "Alpha", 200.0, 0.0, 255.0, 0);
      this.dynamicKeyTime = new DoubleValue(this, "DynamicKeyTime", 500.0, 0.0, 2000.0, 0);
      StringValue booleansSetting2 = new StringValue(this, "Descriptions", "Default", new String[]{"Default"});
      listener = () -> this.reloadSettingDescriptionsAsync();
      this.descriptions = (StringValue)booleansSetting2.withChangeListener(listener);
      StringValue booleansSetting3 = new StringValue(this, "SettingNames", "English_Default", new String[]{"English_Default", "English_New"});
      listener = () -> {
         CompletableFuture.runAsync(() -> this.reloadSettingNames());
      };
      this.settingNames = (StringValue)booleansSetting3.withChangeListener(listener);
      this.moduleDescriptions = new BooleanValue(this, "ModuleDescriptions", true);
      this.settingDescriptions = new BooleanValue(this, "SettingDescriptions", true);
      this.colors = new SettingGroup(this, "Colors");
      Color color2 = new Color(40, 39, 39, 200);
      SettingGroup colors2 = this.colors;
      Color color3 = color2;
      String str2 = "BackgroundColor";
      this.backgroundColor = new ColorSetting(this, str2, color3, colors2);
      color2 = new Color(40, 39, 39);
      colors2 = this.colors;
      color3 = color2;
      str2 = "OutlineColor";
      this.outlineColor = new ColorSetting(this, str2, color3, colors2);
      color2 = new Color(34, 34, 34);
      colors2 = this.colors;
      color3 = color2;
      str2 = "HeaderColor";
      this.headerColor = new ColorSetting(this, str2, color3, colors2);
      color2 = new Color(185, 187, 190);
      colors2 = this.colors;
      color3 = color2;
      str2 = "TextColor";
      this.textColor = new ColorSetting(this, str2, color3, colors2);
      color2 = new Color(41, 146, 222);
      colors2 = this.colors;
      color3 = color2;
      str2 = "TextColorHover";
      this.hoverTextColor = new ColorSetting(this, str2, color3, colors2).withClientColorDefault(true).withDefaultClientColorAlpha((short)255);
      color2 = new Color(0, 214, 0);
      colors2 = this.colors;
      color3 = color2;
      str2 = "TrueColor";
      this.enabledColor = new ColorSetting(this, str2, color3, colors2);
      color2 = new Color(214, 0, 0);
      colors2 = this.colors;
      color3 = color2;
      str2 = "FalseColor";
      this.disabledColor = new ColorSetting(this, str2, color3, colors2);
      this.setKeyCode((byte)54);
      this.setToggleSoundEnabled(false);
   }

   @Override
   public void onEnable() {
      if (mc.currentScreen instanceof GuiContainer && !this.openInInventory.getValue()) {
         this.toggle();
      } else {
         NekoAug.getInstance().getConfigManager().snapshotAll();
         NekoAug.getInstance().getDiscordRpcManager().start();
         if (mc.thePlayer != null && mc.theWorld != null) {
            if (mc.currentScreen != null) {
               mc.thePlayer.closeScreen();
            }

            mc.displayGuiScreen(NekoAug.getInstance().getClickGui());
         }
      }
   }

   @Override
   public void onDisable() {
      NekoAug.getInstance().getConfigManager().snapshotAll();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)8);
      this.toggleEventSubscription((byte)40);
   }

   @Override
   public void onTick2() {
      if (!(mc.currentScreen instanceof ClickGuiScreen) && this.isToggled()) {
         this.toggle();
      }
   }

   @Override
   public void onDownloadTerrain() {

      for (Module module : (Iterable<Module>)(ClientManagers.moduleManager.getModules())) {
         module.setName(this.germanMode.getValue() ? module.getGermanName() : module.getName());
      }
   }

   private void sortCategoryModules() {
      switch (this.sorting.getSelectedValue()) {
         case "Random":
            for (Categorys categorys2 : Categorys.values()) {
               if (!categorys2.hidden) {
                  categorys2.getModules().clear();
                  categorys2.getModules().addAll(categorys2.getDisplayModules());
               }
            }
            break;
         case "Alphabet":
            for (Categorys categorys3 : Categorys.values()) {
               if (!categorys3.hidden) {
                  categorys3.getModules().sort(Comparator.comparing(Module::getName2));
               }
            }
            break;
         case "Length":
            for (Categorys categorys4 : Categorys.values()) {
               if (!categorys4.hidden) {
                  categorys4.getModules().sort(Comparator.comparingDouble(obj -> getModuleNameLengthSortKey((Module)obj)));
               }
            }
      }
   }

   private static double getModuleNameLengthSortKey(Module module) {
      CustomFontUtil moduleFont = NekoAug.getInstance().getClickGui().getMainWindow().getModuleFont();
      String str = module.getName2();
      return (double)(1000.0F - moduleFont.getStringWidth(str));
   }

   private void reloadSettingNames() {
      NekoAug.getInstance().getSettingNameManager().loadLanguageFile(this.settingNames.getSelectedValue());
   }

   private void reloadSettingDescriptionsAsync() {
      CompletableFuture.runAsync(() -> this.reloadSettingDescriptions());
   }

   private void reloadSettingDescriptions() {
      NekoAug.getInstance().getSettingDescriptionManager().loadDescriptions(this.descriptions.getSelectedValue());
   }




}
