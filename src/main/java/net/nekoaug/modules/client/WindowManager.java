package net.nekoaug.modules.client;

import java.awt.Color;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.atomic.AtomicBoolean;
import net.nekoaug.NekoAug;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.minecraft.client.multiplayer.ServerData;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.EnumSettingOption;
import net.nekoaug.settings.NamedOptionSetting;
import net.nekoaug.settings.TextInputSetting;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.Display;

/**
 * Client window management: rewrites the game window title and icon while it is
 * enabled and restores whatever was there before once it is switched off.
 *
 * Default title: "NekoAugutus &lt;version&gt; | &lt;world&gt;", where %world% is the
 * name of the loaded singleplayer world or the address of the server you joined.
 * WindowManager provides ready-made presets (Minecraft, SoraClient, Loftily B43,
 * Lunar Client) plus a fully editable custom layout.
 * Default icon : assets/nekoaug/pictures/clienticon/neko (16x/32x)
 *
 * Every window mutation is funnelled through the Minecraft main thread: LWJGL 2
 * takes its own Display lock inside Display.setTitle/setIcon, so calling them
 * from the tick timer while the render thread does the same deadlocks the game.
 */
public class WindowManager extends Module {
   public static final String DEFAULT_TITLE = "NekoAugutus %version% | %world%";

   private static final Logger LOGGER = LogManager.getLogger("WindowManager");

   private final NamedOptionSetting preset;
   private final TextInputSetting titleTemplate;
   private final TextInputSetting timeFormat;
   private final BooleanValue nekoIcon;

   private final AtomicBoolean applyPending = new AtomicBoolean(false);

   private String savedTitle = null;
   private int savedIconMode = 0;
   private boolean captured = false;
   private boolean lastIconState = true;
   private boolean loggedApply = false;

   private Timer timer;
   private boolean selfTestStarted = false;

   public WindowManager() {
      super("WindowManager", "Fensterverwaltung", new Color(178, 124, 255), Categorys.CLIENT);
      this.preset = new NamedOptionSetting(this, "Preset", TitlePreset.NEKO_AUGUTUS, TitlePreset.values());
      this.titleTemplate = new TextInputSetting(this, "Title", DEFAULT_TITLE);
      this.timeFormat = new TextInputSetting(this, "TimeFormat", "HH:mm:ss");
      this.nekoIcon = new BooleanValue(this, "NekoIcon", true);
   }

   /** Currently selected title layout; falls back to the default preset. */
   private TitlePreset selectedPreset() {
      EnumSettingOption option = this.preset == null ? null : this.preset.getSelectedOption();
      return option instanceof TitlePreset ? (TitlePreset)option : TitlePreset.NEKO_AUGUTUS;
   }

   /**
    * The active layout: a preset is fixed, CUSTOM reads the editable Title
    * setting. Blank custom templates fall back to the default preset.
    */
   private String activeTemplate() {
      TitlePreset selected = this.selectedPreset();

      if (selected != TitlePreset.CUSTOM) {
         return selected.getTemplate();
      }

      String template = this.titleTemplate.getValue();
      return template == null || template.trim().isEmpty() ? DEFAULT_TITLE : template;
   }

   @Override
   public void onClientInit() {
      // The client should look branded without the user having to dig through the
      // GUI first; a stored config still wins because it is applied afterwards.
      LOGGER.info("[WindowManager] onClientInit, toggled=" + this.isToggled());

      if (!this.isToggled()) {
         this.setToggled(true);
      }
   }

   @Override
   public void onEnable() {
      LOGGER.info("[WindowManager] enable, displayCreated=" + Display.isCreated() + ", selftest=" + Boolean.getBoolean("nekoaug.windowManager.selftest"));
      this.captured = false;
      this.loggedApply = false;
      this.startTimer();
      this.applyWindow();
      this.startSelfTestIfRequested();
   }

   @Override
   public void onDisable() {
      LOGGER.info("[WindowManager] disable");
      this.stopTimer();
      this.runOnMainThread(new Runnable() {
         @Override
         public void run() {
            try {
               WindowManager.this.restoreCapture();
               Display.setTitle(WindowManager.this.savedTitle == null
                     ? WindowManager.this.defaultPlainTitle()
                     : WindowManager.this.savedTitle);
               WindowManager.this.mc.setWindowIcon(WindowManager.this.savedIconMode == 1);
            } catch (Throwable throwable) {
               // The window may already be gone while the game is shutting down.
            }
         }
      });
      this.captured = false;
   }

   @Override
   public void updateEventSubscriptions() {
   }

   /** Re-applies title and icon; safe to call from any thread. */
   public void applyWindow() {
      if (mc.isCallingFromMinecraftThread()) {
         this.applyNow();
         return;
      }

      if (!this.applyPending.compareAndSet(false, true)) {
         return;
      }

      try {
         mc.addScheduledTask(new Runnable() {
            @Override
            public void run() {
               WindowManager.this.applyPending.set(false);
               WindowManager.this.applyNow();
            }
         });
      } catch (Throwable throwable) {
         this.applyPending.set(false);
      }
   }

   /** Expands %version%, %world% and %time% in the active layout. */
   public String buildTitle() {
      String template = this.activeTemplate();

      String time;

      try {
         time = new SimpleDateFormat(this.timeFormat.getValue(), Locale.ROOT).format(new Date());
      } catch (Throwable throwable) {
         time = new SimpleDateFormat("HH:mm:ss", Locale.ROOT).format(new Date());
      }

      return template.replace("%version%", this.versionLabel())
            .replace("%world%", this.worldLabel())
            .replace("%time%", time);
   }

   /**
    * What the window shows after the "|" separator: the server address when
    * playing online, the save folder in singleplayer and the plain game version
    * while sitting in the main menu.
    */
   private String worldLabel() {
      try {
         if (this.mc.theWorld != null) {
            ServerData server = this.mc.getCurrentServerData();

            if (server != null && server.serverIP != null && !server.serverIP.trim().isEmpty()) {
               return server.serverIP.trim();
            }

            String name = this.mc.theWorld.getWorldInfo() == null ? null
                  : this.mc.theWorld.getWorldInfo().getWorldName();

            if (name != null && !name.trim().isEmpty()) {
               return name.trim();
            }
         }
      } catch (Throwable throwable) {
         // Window titles are cosmetic: never let a missing world break them.
      }

      return "Minecraft " + this.mc.getVersion();
   }

   private void applyNow() {
      try {
         this.applyUnsafe();
      } catch (Throwable throwable) {
         LOGGER.warn("[WindowManager] apply failed: " + throwable);
      }
   }

   private void applyUnsafe() {
      if (!Display.isCreated()) {
         return;
      }

      this.capture();

      boolean useNekoIcon = this.nekoIcon.getValue();

      if (useNekoIcon != this.lastIconState) {
         this.lastIconState = useNekoIcon;
         mc.setWindowIcon(!useNekoIcon);
      }

      String title = this.buildTitle();

      if (!title.equals(Display.getTitle())) {
         Display.setTitle(title);
      }

      if (!this.loggedApply) {
         this.loggedApply = true;
         LOGGER.info("[WindowManager] applied: " + title);
         System.out.println("[NekoAug] window managed: title=\"" + title + "\" icon="
               + (useNekoIcon ? "neko" : "vanilla"));
      }
   }

   private void runOnMainThread(Runnable runnable) {
      try {
         if (mc.isCallingFromMinecraftThread()) {
            runnable.run();
         } else {
            mc.addScheduledTask(runnable);
         }
      } catch (Throwable throwable) {
      }
   }

   private String versionLabel() {
      String version = NekoAug.getInstance().getVersion();

      if (version == null) {
         return "";
      }

      return version.startsWith("b") ? version.substring(1) : version;
   }

   private String defaultPlainTitle() {
      return NekoAug.getInstance().getName() + " " + NekoAug.getInstance().getVersion();
   }

   private void capture() {
      if (this.captured) {
         return;
      }

      this.captured = true;
      this.savedTitle = Display.getTitle();
      this.savedIconMode = mc.getWindowIconMode();
      this.lastIconState = !this.nekoIcon.getValue();
   }

   private void restoreCapture() {
      if (!this.captured) {
         this.captured = true;
         this.savedTitle = this.defaultPlainTitle();
         this.savedIconMode = mc.getWindowIconMode();
      }
   }

   /**
    * Launch-time regression check for the "restore on disable" requirement. Only
    * active with -Dnekoaug.windowManager.selftest=true: switches the module off
    * after 8 s and back on after 11 s, logging the observed title each time.
    */
   private void startSelfTestIfRequested() {
      if (this.selfTestStarted || !Boolean.getBoolean("nekoaug.windowManager.selftest")) {
         return;
      }

      this.selfTestStarted = true;

      final WindowManager self = this;
      final Timer selfTest = new Timer("NekoAug-WindowSelfTest", true);

      selfTest.schedule(new TimerTask() {
         @Override
         public void run() {
            self.setToggled(false);
            WindowManager.this.runOnMainThread(new Runnable() {
               @Override
               public void run() {
                  LOGGER.info("[WindowManager] self-test disabled, title=\"" + Display.getTitle() + "\" iconMode=" + WindowManager.this.mc.getWindowIconMode());
               }
            });
         }
      }, 8000L);

      selfTest.schedule(new TimerTask() {
         @Override
         public void run() {
            self.setToggled(true);
            WindowManager.this.runOnMainThread(new Runnable() {
               @Override
               public void run() {
                  LOGGER.info("[WindowManager] self-test re-enabled, title=\"" + Display.getTitle() + "\"");
               }
            });
         }
      }, 11000L);
   }

   private void startTimer() {
      this.stopTimer();
      this.timer = new Timer("NekoAug-Window", true);
      this.timer.schedule(new TimerTask() {
         @Override
         public void run() {
            WindowManager.this.applyWindow();
         }
      }, 0L, 500L);
   }

   private void stopTimer() {
      if (this.timer != null) {
         this.timer.cancel();
         this.timer = null;
      }
   }
}
