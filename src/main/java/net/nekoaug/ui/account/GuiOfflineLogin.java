package net.nekoaug.ui.account;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.Session;
import net.nekoaug.ui.NekoAugGuiScreen;

/**
 * Offline (cracked) login: builds a legacy session for a chosen user name.
 * The name is remembered in nekoaug/offline_username.txt so the field is
 * pre-filled next time, but the session itself only lives for this run --
 * the launcher always passes its own --username on start.
 */
public class GuiOfflineLogin extends NekoAugGuiScreen {

   private static final String[] SUGGESTIONS = {
      "Neko", "NekoAug", "Kuroneko", "ShiroNeko", "Player"
   };

   private final GuiScreen parent;
   private GuiTextField nameField;
   private String status = "";

   public GuiOfflineLogin(GuiScreen parent) {
      super(parent);
      this.parent = parent;
      this.setParentScreen(parent);
   }

   private static File storageFile() {
      File dir = new File(Minecraft.getMinecraft().mcDataDir, "nekoaug");
      if (!dir.exists()) {
         dir.mkdirs();
      }
      return new File(dir, "offline_username.txt");
   }

   private static String loadRememberedName() {
      try {
         File file = storageFile();
         if (!file.exists()) {
            return "";
         }
         String text = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8).trim();
         return isValidName(text) ? text : "";
      } catch (Throwable throwable) {
         return "";
      }
   }

   private static void rememberName(String name) {
      try {
         Files.write(storageFile().toPath(), name.getBytes(StandardCharsets.UTF_8));
      } catch (IOException ioexception) {
         System.out.println("[NekoAug] could not remember offline name: " + ioexception);
      }
   }

   private static boolean isValidName(String name) {
      if (name == null || name.length() < 3 || name.length() > 16) {
         return false;
      }
      for (int i = 0; i < name.length(); i++) {
         char c0 = name.charAt(i);
         boolean allowed = c0 >= 'a' && c0 <= 'z' || c0 >= 'A' && c0 <= 'Z' || c0 >= '0' && c0 <= '9' || c0 == '_';
         if (!allowed) {
            return false;
         }
      }
      return true;
   }

   /** Same algorithm vanilla servers use for offline UUIDs. */
   public static String offlineUuid(String name) {
      return UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8))
         .toString()
         .replace("-", "");
   }

   @Override
   public void initContent() {
      int centerX = this.getCenterX();
      int centerY = this.getCenterY();

      this.nameField = this.addTextField(centerX - 100, centerY - 18, 200, 20);
      this.nameField.setMaxStringLength(16);
      this.nameField.setFocused(true);

      String remembered = loadRememberedName();
      if (remembered.length() == 0) {
         remembered = Minecraft.getMinecraft().getSession().getUsername();
         if (!isValidName(remembered)) {
            remembered = "NekoPlayer";
         }
      }
      this.nameField.setText(remembered);
      this.nameField.setCursorPositionEnd();

      this.addButton(centerX - 100, centerY + 8, (short)98, (byte)20, "登录", button -> this.doLogin());
      this.addButton(centerX + 2, centerY + 8, (short)98, (byte)20, "取消", button -> this.openScreen(this.parent));
      this.addButton(centerX - 100, centerY + 32, (short)98, (byte)20, "随机名字", button -> this.nameField.setText(this.randomName()));
      this.addButton(centerX + 2, centerY + 32, (short)98, (byte)20, "粘贴", button -> this.nameField.setText(GuiScreen.getClipboardString()));
   }

   private String randomName() {
      return SUGGESTIONS[(int)(Math.random() * SUGGESTIONS.length)] + (int)(Math.random() * 900 + 100);
   }

   private void doLogin() {
      String name = this.nameField.getText() == null ? "" : this.nameField.getText().trim();
      if (!isValidName(name)) {
         this.status = "§c名字需为 3-16 位字母/数字/下划线";
         return;
      }

      Minecraft minecraft = Minecraft.getMinecraft();
      String uuid = offlineUuid(name);
      minecraft.setSession(new Session(name, uuid, "0", "legacy", null, null));
      rememberName(name);

      this.status = "§a已登录离线账号: " + name;
      System.out.println("[NekoAug] offline login: name=" + name + " uuid=" + uuid);

      if (minecraft.thePlayer != null && minecraft.ingameGUI != null) {
         minecraft.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText("[NekoAug] 离线登录: " + name));
      }

      this.openScreen(this.parent);
   }

   @Override
   public void keyTyped(char typedChar, int keyCode) throws IOException {
      if (keyCode == 28) {
         this.doLogin();
         return;
      }
      super.keyTyped(typedChar, keyCode);
   }

   @Override
   public void drawContent(int mouseX, int mouseY, float partialTicks) {
      int centerX = this.getCenterX();
      int centerY = this.getCenterY();

      this.drawCenteredString("离线登录", centerX, centerY - 62, -1);
      this.drawCenteredString("§7输入用户名后点击登录（仅本地会话，不验证密码）", centerX, centerY - 46, -1);

      String current = Minecraft.getMinecraft().getSession().getUsername();
      this.drawCenteredString("§7当前账号: §f" + current, centerX, centerY + 60, -1);
      if (this.status.length() > 0) {
         this.drawCenteredString(this.status, centerX, centerY + 76, -1);
      }
   }
}
