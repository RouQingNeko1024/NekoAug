package net.nekoaug.modules.client;

import net.nekoaug.settings.EnumSettingOption;

/**
 * Ready-made window title layouts offered by {@link WindowManager}.
 *
 * Placeholders understood by the manager:
 *   %version% - client version ("4.23.3")
 *   %world%   - current world / server name
 *   %time%    - clock, formatted with the TimeFormat setting
 */
public enum TitlePreset implements EnumSettingOption {
   NEKO_AUGUTUS("NekoAugutus | World", "NekoAugutus %version% | %world%"),
   MINECRAFT_1_8_9("Minecraft 1.8.9", "Minecraft 1.8.9"),
   SORA_CLIENT("SoraClient | World", "SoraClient | %world%"),
   LOFTILY_B43("Loftily B43 | World", "Loftily B43 | %world%"),
   LUNAR_CLIENT_1_8_9("LunarClient 1.8.9 | World", "Lunar Client 1.8.9 (v2.23.13-2645) | %world%"),
   CUSTOM("Custom", null);

   private final String displayName;
   private final String template;

   TitlePreset(String displayName, String template) {
      this.displayName = displayName;
      this.template = template;
   }

   @Override
   public String getDisplayName() {
      return this.displayName;
   }

   /** Fixed layout, or null when the editable Title setting should be used. */
   public String getTemplate() {
      return this.template;
   }
}
