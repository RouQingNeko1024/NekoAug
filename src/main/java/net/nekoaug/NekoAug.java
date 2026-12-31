package net.nekoaug;

import net.nekoaug.clickgui.ClickGuiScreen;
import net.nekoaug.commands.CommandManager;
import net.nekoaug.config.ConfigManager;
import net.nekoaug.config.AutoSaveManager;
import net.nekoaug.cosmetics.MoreCosmeticsBootstrap;
import net.nekoaug.discord.DiscordRpcManager;
import net.nekoaug.font.FontManager;
import net.nekoaug.modules.ModuleRegistry;
import net.nekoaug.modules.misc.helper.EventWarmupDummyModule;
import net.nekoaug.quests.QuestManager;
import net.nekoaug.settings.Setting;
import net.nekoaug.settings.SettingDescriptionManager;
import net.nekoaug.settings.SettingManager;
import net.nekoaug.settings.SettingNameManager;
import net.nekoaug.settings.options.NotificationCategoryOption;
import net.nekoaug.ui.menu.ChangeLogLoader;
import net.nekoaug.ui.menu.ClientTabManager;
import net.nekoaug.ui.notifications.NotificationLevel;
import net.nekoaug.ui.notifications.NotificationManager;
import net.nekoaug.utils.ChatUtil;
import net.nekoaug.utils.MinotarAvatarCache;
import net.nekoaug.utils.MouseWheelTracker;
import net.nekoaug.utils.PlayerRotationHandler;
import net.nekoaug.utils.ProtectorManager;
import net.nekoaug.utils.SystemTrayNotifier;
import net.nekoaug.utils.audio.ClientSounds;
import net.nekoaug.utils.file.ClientFileUtil;
import net.nekoaug.utils.file.ClientPaths;
import net.nekoaug.utils.network.ProxyEntry;
import net.nekoaug.utils.rotation.RotationController;
import net.nekoaug.utils.rotation.YawPitchHelper;
import net.nekoaug.utils.shader.BackgroundShaderManager;
import net.nekoaug.vendor.ClientUserProfile;
import net.airplus.via.NekoProtocol;
import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import net.nekoaug.modules.ModuleManager;
import net.nekoaug.utils.TimeHelper;
import net.minecraft.client.Minecraft;

public class NekoAug {
   public final boolean devMode;
   public final boolean betaMode;
   private static final NekoAug INSTANCE = new NekoAug();
   private final String name;
   private final String version;
   private final String authors;
   private int clientColor;
   private final ModuleRegistry moduleRegistry;
   private ModuleManager moduleManager;
   private SettingManager settingManager;
   private CommandManager commandManager;
   private final ClientTabManager clientTabManager;
   private final ChangeLogLoader changeLogLoader;
   private ClickGuiScreen clickGui;
   private ClientPaths clientPaths;
   private BackgroundShaderManager backgroundShaderManager;
   private RotationController rotationController;
   private SettingDescriptionManager settingDescriptionManager;
   private SettingNameManager settingNameManager;
   private ConfigManager configManager;
   private YawPitchHelper yawPitchHelper;
   private ProxyEntry proxy;
   private MouseWheelTracker mouseWheelTracker;
   private final DiscordRpcManager discordRpcManager;
   public boolean firstStart;
   private final TimeHelper timeHelper;
   private final ProtectorManager protectorManager;
   private ClientUserProfile userProfile;
   private QuestManager questManager;
   private EventWarmupDummyModule eventWarmupDummyModule;
   private boolean configEditingEnabled;
   private boolean shuttingDown;
   private String sessionToken;
   private static boolean initialized = false;
   public static byte[] handshakeKeyBytes;

   public static NekoAug getInstance() {
      return INSTANCE;
   }

   public NekoAug() {
      super();
      this.devMode = false;
      this.betaMode = false;
      this.name = "nekoaug";
      this.version = "1.30";
      this.authors = "NekoBanka, EDNeko";
      this.clientColor = new Color(41, 146, 222).getRGB();
      this.proxy = null;
      this.firstStart = true;
      this.questManager = null;
      this.configEditingEnabled = true;
      this.shuttingDown = false;
      this.moduleRegistry = new ModuleRegistry();
      this.clientTabManager = new ClientTabManager();
      this.changeLogLoader = new ChangeLogLoader();
      this.discordRpcManager = new DiscordRpcManager();
      this.timeHelper = new TimeHelper();
      this.protectorManager = new ProtectorManager();
      this.userProfile = new ClientUserProfile();
   }

   private static long __t0;
   private static long __p0;

   private static void __markStart() {
      __t0 = System.nanoTime();
      __p0 = __t0;
      System.out.println("[NekoTiming] start @" + new java.text.SimpleDateFormat("HH:mm:ss.SSS").format(new java.util.Date()));
   }

   private static void __mark(String name) {
      long now = System.nanoTime();
      System.out.println("[NekoTiming] " + name + " " + (now - __p0) / 1000000L + "ms total=" + (now - __t0) / 1000000L + "ms");
      __p0 = now;
   }

   public void preStart() {
   }

   public void start() {
      __markStart();
      MoreCosmeticsBootstrap.initialize(1);
      __mark("MoreCosmeticsBootstrap");

      try {
         this.initializeClient();
      } catch (Throwable e) {
         e.printStackTrace();
      }
   }

   private void initializeClient() throws IOException, InterruptedException {
      if (initialized) {
         return;
      }

      initialized = true;
      Setting.notifyListenersOnConfigLoad = true;
      this.yawPitchHelper = new PlayerRotationHandler();
      __mark("PlayerRotationHandler");
      this.mouseWheelTracker = new MouseWheelTracker();
      __mark("MouseWheelTracker");
      this.shuttingDown = false;
      SystemTrayNotifier.init();
      __mark("SystemTrayNotifier.init");
      FontManager.initFonts();
      __mark("FontManager.initFonts");
      this.protectorManager.init();
      __mark("protectorManager.init");
      this.rotationController = new RotationController(this.getVersion());
      __mark("RotationController");
      this.settingManager = new SettingManager();
      __mark("new SettingManager");
      this.settingManager.updateSessionToken(this.getName());
      __mark("updateSessionToken");
      this.moduleManager = new ModuleManager();
      __mark("new ModuleManager");
      this.configManager = new ConfigManager();
      __mark("new ConfigManager");
      this.moduleManager.initModules();
      __mark("initModules");
      this.settingDescriptionManager = new SettingDescriptionManager();
      __mark("new SettingDescriptionManager");
      this.settingNameManager = new SettingNameManager();
      __mark("new SettingNameManager");
      this.moduleManager.autoDisable.initModuleSettings(this.moduleManager);
      __mark("autoDisable.initModuleSettings");
      this.commandManager = new CommandManager();
      __mark("new CommandManager");
      this.changeLogLoader.loadChangelog();
      __mark("loadChangelog");
      this.clientPaths = new ClientPaths();
      __mark("new ClientPaths");
      ClientPaths.init();
      __mark("ClientPaths.init");
      this.backgroundShaderManager = new BackgroundShaderManager();
      __mark("new BackgroundShaderManager");
      ClientManagers.init();
      __mark("ClientManagers.init");
      this.clickGui = new ClickGuiScreen();
      __mark("new ClickGuiScreen");
      this.settingDescriptionManager.initialize();
      __mark("settingDescriptionManager.initialize");
      this.settingNameManager.initialize();
      __mark("settingNameManager.initialize");
      this.clientTabManager.initTabs();
      __mark("initTabs");
      this.configManager.loadAll();
      __mark("configManager.loadAll");
      try {
         AutoSaveManager.INSTANCE.restoreIfPresent();
      } catch (Throwable throwable) {
         System.out.println("[AutoSave] restoreIfPresent failed: " + throwable);
      }
      try {
         AutoSaveManager.INSTANCE.start();
      } catch (Throwable throwable) {
         System.out.println("[AutoSave] start failed: " + throwable);
      }
      MinotarAvatarCache.preloadAccountAvatars();
      __mark("preloadAccountAvatars");

      try {
         ClientFileUtil.extractResource(
            "assets/nekoaug/sounds/alarm.ogg",
            this.getName().toLowerCase() + "/sounds",
            false
         );
      } catch (Exception e) {
         System.err.println("Failed to save sound");
      }
      __mark("extractResource(alarm.ogg)");
      try {
         net.nekoaug.utils.TexProbe.runIfRequested();
      } catch (Throwable throwableTex) {
         System.out.println("[TexProbe] hook failed: " + throwableTex);
      }

      CompletableFuture.runAsync(() -> {
         try {
            NekoProtocol.initialize();
         } catch (Throwable e2) {
            e2.printStackTrace();
         }
      });
   }

   public static byte[] longToBytes(long l, long l2) {
      byte[] bytes = new byte[8];

      for (int i = 7; i >= 0; i--) {
         bytes[i] = (byte)((int)(l & 255L));
         l >>= 8;
      }

      return bytes;
   }

   private void sleepTick() {
      try {
         Thread.sleep(1L);
      } catch (InterruptedException e) {
         throw new RuntimeException(e);
      }
   }

   public void stop() {
      if (Minecraft.getMinecraft() != null && Minecraft.getMinecraft().getSession() != null) {
         Minecraft.getMinecraft().getSession().updatePlayTime(false);
      }

      if (getInstance().getQuestManager() != null) {
         getInstance().getQuestManager().deactivateAllQuests();
      }

      this.configManager.saveAll();

      try {
         Thread.sleep(200L);
      } catch (InterruptedException e) {
         throw new RuntimeException(e);
      }
   }

   public String getName() {
      return "nekoaug";
   }

   public String getVersion() {
      return this.version;
   }

   public String getAuthors() {
      return "NekoBanka,EDNeko";
   }

   public int getClientColor() {
      return this.clientColor;
   }

   public void setClientColor(int n) {
      this.clientColor = n;
   }

   public ModuleManager getModuleManager() {
      return this.moduleManager;
   }

   public SettingManager getSettingManager() {
      return this.settingManager;
   }

   public CommandManager getCommandManager() {
      return this.commandManager;
   }

   public ClientPaths getClientPaths() {
      return this.clientPaths;
   }

   public BackgroundShaderManager getBackgroundShaderManager() {
      return this.backgroundShaderManager;
   }

   public YawPitchHelper getYawPitchHelper() {
      return this.yawPitchHelper;
   }

   public ModuleRegistry getModuleRegistry() {
      return this.moduleRegistry;
   }

   public ClickGuiScreen getClickGui() {
      return this.clickGui;
   }

   public MouseWheelTracker getMouseWheelTracker() {
      return this.mouseWheelTracker;
   }

   public DiscordRpcManager getDiscordRpcManager() {
      return this.discordRpcManager;
   }

   public RotationController getRotationController() {
      return this.rotationController;
   }

   public void setBackgroundShaderManager(BackgroundShaderManager backgroundShaderManager2) {
      this.backgroundShaderManager = backgroundShaderManager2;
   }

   public void setMouseWheelTracker(MouseWheelTracker mouseWheelTracker2) {
      this.mouseWheelTracker = mouseWheelTracker2;
   }

   public TimeHelper getTimeHelper() {
      return this.timeHelper;
   }

   public ClientTabManager getClientTabManager() {
      return this.clientTabManager;
   }

   public ChangeLogLoader getChangeLogLoader() {
      return this.changeLogLoader;
   }

   public static byte[] readAllBytes(InputStream in, int n, long l) throws IOException {
      int n2 = 2147483639;
      int n4 = n;
      byte[] bytes = new byte[n];
      int n5 = 0;

      while (true) {
         int n6;
         while ((n6 = in.read(bytes, n5, n4 - n5)) > 0) {
            n5 += n6;
         }

         if (n6 < 0 || (n6 = in.read()) < 0) {
            return n4 == n5 ? bytes : Arrays.copyOf(bytes, n5);
         }

         if (n4 <= n2 - n4) {
            n4 = Math.max(n4 << 1, 8192);
         } else {
            if (n4 == n2) {
               throw new OutOfMemoryError("Required array size too large");
            }

            n4 = n2;
         }

         bytes = Arrays.copyOf(bytes, n4);
         bytes[n5++] = (byte)n6;
      }
   }

   public ProtectorManager getProtectorManager() {
      return this.protectorManager;
   }

   public String getUsername() {
      return this.getUserProfile() == null ? "" : this.getUserProfile().getUsername();
   }

   public int getUserLevel() {
      return this.getUserProfile().getLevel();
   }

   public String getUserRank() {
      return this.getUserProfile().getRankName();
   }

   public String getUserRankColor() {
      return this.getUserProfile().getRankColor();
   }

   public int getUserExperience() {
      return this.getUserProfile().getExperience();
   }

   public ProxyEntry getProxy() {
      return this.proxy;
   }

   public synchronized void setProxy(ProxyEntry proxyEntry) {
      this.proxy = proxyEntry;
   }

   public void setYawPitchHelper(PlayerRotationHandler playerRotationHandler) {
      this.yawPitchHelper = playerRotationHandler;
   }

   public SettingDescriptionManager getSettingDescriptionManager() {
      return this.settingDescriptionManager;
   }

   public SettingNameManager getSettingNameManager() {
      return this.settingNameManager;
   }

   public String getSessionToken() {
      return this.sessionToken;
   }

   public ConfigManager getConfigManager() {
      return this.configManager;
   }

   public ClientUserProfile getUserProfile() {
      return this.userProfile;
   }

   public void setUserProfile(ClientUserProfile clientUserProfile) {
      if (this.userProfile != null) {
         if (clientUserProfile.getExperience() != this.userProfile.getExperience() && this.userProfile.getExperience() != -1 && clientUserProfile.getExperience() != -1) {
            ClientSounds.playSound(ClientSounds.NekoAug_TEXTURE8);
            int n = Math.abs(this.userProfile.getExperience() - clientUserProfile.getExperience());
            ChatUtil.sendChat3("§cCongratulations. You earned §6" + n + "§c ep!");
            if (getInstance().getModuleManager().notifications.isToggled() && NotificationCategoryOption.LEVEL_SYSTEM.isSelected()) {
               NotificationManager.pushNotification("Levelsystem", "You earned " + n + " ep!", NotificationLevel.INFO);
            }
         }

         if (clientUserProfile.getLevel() != this.userProfile.getLevel() && this.userProfile.getLevel() != -1 && clientUserProfile.getLevel() != -1) {
            ClientSounds.playSound(ClientSounds.NekoAug_TEXTURE9);
            ChatUtil.sendChat3("§cCongratulations. You are now level §6" + clientUserProfile.getLevel() + "§c!");
            if (getInstance().getModuleManager().notifications.isToggled() && NotificationCategoryOption.LEVEL_SYSTEM.isSelected()) {
               NotificationManager.pushNotification("Levelsystem", "You are now level " + clientUserProfile.getLevel() + "!", NotificationLevel.INFO);
            }
         }
      }

      this.userProfile = clientUserProfile;
   }

   public QuestManager getQuestManager() {
      return this.questManager;
   }

   public void setQuestManager(QuestManager questManager2) {
      this.questManager = questManager2;
   }

   public EventWarmupDummyModule getEventWarmupDummyModule() {
      return this.eventWarmupDummyModule;
   }

   public void setEventWarmupDummyModule(EventWarmupDummyModule event) {
      this.eventWarmupDummyModule = event;
   }

   public boolean isConfigEditingEnabled() {
      return this.configEditingEnabled;
   }

   public void setConfigEditingEnabled(boolean flag) {
      this.configEditingEnabled = flag;
   }
}
