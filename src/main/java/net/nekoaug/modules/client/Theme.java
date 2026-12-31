package net.nekoaug.modules.client;

import java.awt.Color;
import net.nekoaug.ClientManagers;
import net.nekoaug.NekoAug;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.ColorSetting;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.settings.StringValue;

/**
 * Theme control for the client: the accent colour used by the main menu panels,
 * the button fill and every other place that draws with the client colour, plus
 * a small switch for the button shape.
 */
public class Theme extends Module {
   public static final String STYLE_ROUNDED = "Rounded";
   public static final String STYLE_RECT = "Rect";
   public static final String STYLE_OUTLINE = "Outline";

   private final SettingGroup appearance;
   private int lastAppliedColor = 0;
   private Integer probeColor = null;

   public final ColorSetting buttonColor;
   public final ColorSetting textColor;
   public final BooleanValue followClientColor;
   public final StringValue buttonStyle;
   public final DoubleValue cornerRadius;
   public final DoubleValue hoverDarken;

   public Theme() {
      super("Theme", "FarbenUndButtons", new Color(41, 146, 222), Categorys.CLIENT);
      this.appearance = new SettingGroup(this, "Appearance");
      this.buttonColor = new ColorSetting(this, "ButtonColor", new Color(41, 146, 222), this.appearance);
      this.textColor = new ColorSetting(this, "TextColor", new Color(255, 255, 255), this.appearance);
      this.followClientColor = new BooleanValue(this, "FollowClientColor", false, this.appearance);
      this.buttonStyle = new StringValue(this, "ButtonStyle", STYLE_ROUNDED, new String[]{STYLE_ROUNDED, STYLE_RECT, STYLE_OUTLINE}, this.appearance);
      this.cornerRadius = new DoubleValue(this, "CornerRadius", 2.0, 0.0, 20.0, 0, this.appearance)
         .visibleWhen(() -> STYLE_ROUNDED.equals(this.buttonStyle.getSelectedValue()));
      this.hoverDarken = new DoubleValue(this, "HoverDarken", 0.15, 0.0, 0.6, 2, this.appearance);
   }

   @Override
   public void onClientInit() {
      this.setToggled(true);
   }

   @Override
   public void updateEventSubscriptions() {
   }

   @Override
   public void onEnable() {
      String probe = System.getProperty("nekoaug.theme.probe");
      if (probe != null && !probe.isEmpty()) {
         this.followClientColor.setValue(false);
         this.probeColor = (int)Long.parseLong(probe, 16);
         System.out.println("[Theme] probe colour " + probe);
      }

      this.applyThemeColor(true);
      System.out.println("[Theme] enabled, style=" + this.buttonStyle.getSelectedValue()
         + " color=" + Integer.toHexString(buttonFillColor())
         + " radius=" + this.cornerRadius.getValue());
   }

   @Override
   public void onDisable() {
      this.lastAppliedColor = 0;
      System.out.println("[Theme] disabled, restoring default client colour");
      NekoAug.getInstance().setClientColor(new Color(41, 146, 222).getRGB());
   }

   /** Pushes the configured button colour into the client palette. */
   private int applyThemeColor(boolean force) {
      if (this.followClientColor.getValue()) {
         return NekoAug.getInstance().getClientColor();
      }

      int color = this.probeColor != null ? this.probeColor.intValue() : this.buttonColor.getColorInt(0);
      if (force || color != this.lastAppliedColor) {
         this.lastAppliedColor = color;
         NekoAug.getInstance().setClientColor(color);
      }

      return color;
   }

   private boolean isActiveInternal() {
      return this.isToggled();
   }

   public static Theme getTheme() {
      if (ClientManagers.moduleManager == null) {
         return null;
      }

      Theme theme = ClientManagers.moduleManager.theme;
      return theme != null && theme.isActiveInternal() ? theme : null;
   }

   public static boolean isActive() {
      return getTheme() != null;
   }

   /** Fill colour of menu buttons. */
   public static int buttonFillColor() {
      Theme theme = getTheme();
      if (theme == null) {
         return NekoAug.getInstance().getClientColor();
      }

      return theme.applyThemeColor(false);
   }

   public static double hoverDarkenFactor() {
      Theme theme = getTheme();
      return theme == null ? 0.15 : theme.hoverDarken.getValue();
   }

   public static String buttonStyle() {
      Theme theme = getTheme();
      return theme == null ? STYLE_ROUNDED : theme.buttonStyle.getSelectedValue();
   }

   public static float cornerRadius() {
      Theme theme = getTheme();
      return theme == null ? 2.0F : (float)theme.cornerRadius.getValue();
   }

   public static int textColor() {
      Theme theme = getTheme();
      return theme == null ? 14737632 : theme.textColor.getColorInt(0);
   }
}
