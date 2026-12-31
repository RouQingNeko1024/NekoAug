package net.nekoaug.settings.property;


import net.nekoaug.settings.Setting;
@FunctionalInterface
public interface IndexedSettingFactory {
   Setting createSetting(int n);
}
