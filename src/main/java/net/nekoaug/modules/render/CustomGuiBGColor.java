package net.nekoaug.modules.render;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.utils.render.ShaderRenderPass;
import net.nekoaug.events.EventRenderGuiBackground;
import net.nekoaug.settings.options.CustomGuiBgScreenOption;
import net.nekoaug.settings.MultiOptionSetting;
import net.nekoaug.settings.ColorSetting;
import net.nekoaug.events.listeners.RenderGuiBackgroundListener;
import net.nekoaug.render.RenderUtil;
import net.nekoaug.utils.render.BlurShadowManager;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.SettingGroup;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;

public class CustomGuiBGColor extends Module implements RenderGuiBackgroundListener {

   public CustomGuiBGColor() {
       super("CustomGuiBGColor", "EinstellbareFenserHintergrundfarbe", new Color(235, 190, 127), Categorys.RENDER);
      new MultiOptionSetting(this, "Guis", CustomGuiBgScreenOption.values());

      for (CustomGuiBgScreenOption customGuiBgScreenOption : CustomGuiBgScreenOption.values()) {
         SettingGroup doubleValue = new SettingGroup(this, customGuiBgScreenOption.getName(), true);
         String str = customGuiBgScreenOption.getName() + "Color";
         Color color2 = new Color(0, 0, 0, 50);
         CustomGuiBgScreenOption.setBackgroundColorSetting(customGuiBgScreenOption, (ColorSetting)new ColorSetting(this, str, color2, doubleValue).withDisplayName("Color"));
         CustomGuiBgScreenOption.setBlurSetting(customGuiBgScreenOption, (BooleanValue)new BooleanValue(this, customGuiBgScreenOption.getName() + "Blur", false, doubleValue).withDisplayName("Blur"));
      }
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)54);
   }

   @Override
   public void onRenderGuiBackground(EventRenderGuiBackground event) {
      GuiScreen guiScreen = event.getGuiScreen();

      for (CustomGuiBgScreenOption customGuiBgScreenOption : CustomGuiBgScreenOption.values()) {
         if (customGuiBgScreenOption.isSelected() && (Boolean)CustomGuiBgScreenOption.getScreenMatcher(customGuiBgScreenOption).apply(guiScreen)) {
            boolean isGuiLayerEnabled = BlurShadowManager.isGuiLayerEnabled();
            BlurShadowManager.disableGuiLayer();
            int alphaFunc = GlStateManager.getAlphaFunc();
            float alphaRef = GlStateManager.getAlphaRef();
            GlStateManager.alphaFunc(alphaFunc, 0.0F);
            BlurShadowManager.enableOneShotPass(CustomGuiBgScreenOption.getBlurSetting(customGuiBgScreenOption).getValue(), false);
            BlurShadowManager.submitRenderTask(false, shaderRenderPass -> renderGuiBackgroundPass(guiScreen, customGuiBgScreenOption, shaderRenderPass));
            GlStateManager.alphaFunc(alphaFunc, alphaRef);
            if (isGuiLayerEnabled) {
               BlurShadowManager.enableGuiLayer();
            }

            event.cancel();
            return;
         }
      }
   }

   private static void renderGuiBackgroundPass(GuiScreen screen, CustomGuiBgScreenOption customGuiBgScreenOption, ShaderRenderPass shaderRenderPass) {
      if (shaderRenderPass == ShaderRenderPass.BLUR) {
         RenderUtil.drawRect3(0, 0, screen.width, screen.height, -1);
      } else {
         RenderUtil.drawRect3(0, 0, screen.width, screen.height, CustomGuiBgScreenOption.getBackgroundColorSetting(customGuiBgScreenOption).getColorInt((byte)0));
      }
   }

}
