package net.nekoaug.settings;

import net.minecraft.client.Minecraft;
import net.nekoaug.ClientManagers;
import net.nekoaug.font.CustomFontUtil;
import net.nekoaug.modules.Module;
import net.nekoaug.render.RenderUtil;
import net.nekoaug.utils.FileDialogPicker;
import java.io.File;

/**
 * A path setting that never asks the user to type: the value is read-only and a
 * click on the row (or on the trailing 选择 button) opens a file chooser.
 */
public class FileSetting extends TextInputSetting {
   private final String dialogTitle;
   private final String dialogDescription;
   private final String[] extensions;
   private int buttonX = -1000;
   private int buttonY = -1000;
   private int buttonWidth = 34;
   private int buttonHeight = 13;

   public FileSetting(Module module, String name, String defaultValue, SettingGroup group, String dialogTitle,
         String dialogDescription, String[] extensions) {
      super(module, name, defaultValue, false, group);
      this.dialogTitle = dialogTitle;
      this.dialogDescription = dialogDescription;
      this.extensions = extensions;
   }

   @Override
   public void render(int mouseX, int mouseY, int drawX, int drawY, int width, int height,
         CustomFontUtil customFontUtil, boolean visible) {
      super.render(mouseX, mouseY, drawX, drawY, width, height, customFontUtil, visible);
      if (!visible) {
         return;
      }

      int textColor = ClientManagers.moduleManager.clickGui.textColor.getColorInt((byte)0);
      this.buttonX = drawX + width - this.buttonWidth - 5;
      this.buttonY = drawY - 1;
      boolean hovered = RenderUtil.isHovered((float)this.buttonX, (float)this.buttonY, (float)this.buttonWidth,
            (float)this.buttonHeight, mouseX, mouseY)
            || RenderUtil.isHovered((float)(drawX + width - 120), (float)this.buttonY, 120.0F,
                  (float)this.buttonHeight, mouseX, mouseY);
      RenderUtil.drawRect2((float)this.buttonX, (float)this.buttonY, (float)this.buttonWidth,
            (float)this.buttonHeight, hovered ? 0x70FFFFFF : 0x50000000);
      String caption = "选择";
      customFontUtil.drawString(caption,
            (double)(this.buttonX + (this.buttonWidth - (int)customFontUtil.getStringWidth(caption)) / 2.0F),
            (double)(this.buttonY + 2), textColor);
   }

   @Override
   public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
      if (mouseButton != 0) {
         return false;
      }

      int labelWidth = (int)this.renderFont.getStringWidth(this.getDisplayName() + ": ");
      int rowLeft = this.renderX + labelWidth;
      int rowRight = this.renderX + Math.max(this.boundsWidth, labelWidth + 60);
      boolean onRow = mouseY >= this.renderY - 3 && mouseY <= this.renderY + this.buttonHeight + 1;
      if (onRow && mouseX >= rowLeft && mouseX <= rowRight) {
         this.openDialog();
         return true;
      }

      return false;
   }

   @Override
   public void keyTyped(char typedChar, int keyCode) {
      // read-only by design: values come from the file chooser
   }

   /** Opens the chooser; public so modules can trigger it from a command or self-test. */
   public void openPicker() {
      this.openDialog();
   }

   private void openDialog() {
      String current = this.getValue();
      String start = current != null && !current.isEmpty() ? current : System.getProperty("user.home");
      System.out.println("[NekoAug] opening file dialog for " + this.getName() + " at " + start);
      FileDialogPicker.open(this.dialogTitle, this.dialogDescription, start, this.extensions, path -> {
         Runnable task = () -> {
            this.setValue(path);
            System.out.println("[NekoAug] " + this.getName() + " -> " + path);
            this.onPathChanged(path);
         };
         try {
            Minecraft minecraft = Minecraft.getMinecraft();
            if (minecraft != null && !minecraft.isCallingFromMinecraftThread()) {
               minecraft.addScheduledTask(task);
               return;
            }
         } catch (Throwable throwable) {
            ;
         }

         task.run();
      });
   }

   /** Hook for subclasses that want to react to a freshly picked path. */
   protected void onPathChanged(String path) {
   }

   public boolean exists() {
      String value = this.getValue();
      return value != null && !value.isEmpty() && new File(value).isFile();
   }
}
