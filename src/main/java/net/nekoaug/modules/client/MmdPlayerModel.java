package net.nekoaug.modules.client;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.nekoaug.mmd.MmdManager;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.settings.FileSetting;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;

public class MmdPlayerModel extends Module {
   private final SettingGroup group = new SettingGroup(this, "MMD");
   public final FileSetting modelPath = new FileSetting(this, "ModelPath", "", this.group, "閫夋嫨 PMX 妯″瀷",
         "MMD 妯″瀷 (*.pmx)", new String[]{"pmx"}) {
      @Override
      protected void onPathChanged(String path) {
         if (MmdPlayerModel.this.isToggled()) {
            MmdPlayerModel.this.reload();
         }
      }
   };
   public final FileSetting animationPath = new FileSetting(this, "AnimationPath", "", this.group, "閫夋嫨 VMD 鍔ㄤ綔",
         "MMD 鍔ㄤ綔 (*.vmd)", new String[]{"vmd"}) {
      @Override
      protected void onPathChanged(String path) {
         if (MmdPlayerModel.this.isToggled()) {
            MmdPlayerModel.this.reload();
         }
      }
   };
   public final DoubleValue modelScale = new DoubleValue(this, "Scale", 1.0, 0.1, 3.0, 3, this.group);
   public final DoubleValue offsetY = new DoubleValue(this, "OffsetY", 0.0, -2.0, 2.0, 2, this.group);
   public final DoubleValue animationSpeed = new DoubleValue(this, "AnimationSpeed", 1.0, 0.1, 3.0, 2, this.group);
   public final BooleanValue loopAnimation = new BooleanValue(this, "Loop", true, this.group);
   public final net.nekoaug.settings.StringValue modelSelect = new net.nekoaug.settings.StringValue(this, "Model", "", discoverModels(), this.group);
   public final BooleanValue selfModel = new BooleanValue(this, "SelfModel", true, this.group);
   public final BooleanValue firstPersonArms = new BooleanValue(this, "FirstPersonArms", true, this.group);
   public final BooleanValue headTracking = new BooleanValue(this, "HeadTracking", true, this.group);
   public final BooleanValue serverRotation = new BooleanValue(this, "ServerRotation", true, this.group);
   public final BooleanValue otherPlayers = new BooleanValue(this, "OtherPlayers", false, this.group);

   public MmdPlayerModel() {
      super("MMD", "mmd妯″瀷", new Color(255, 128, 192), Categorys.CLIENT);
      this.modelPath.setValue(this.defaultModelPath());
      String overrideModel = System.getProperty("nekoaug.mmd.model");
      if (overrideModel != null && !overrideModel.isEmpty()) {
         this.modelPath.setValue(overrideModel);
      }

      String overrideAnim = System.getProperty("nekoaug.mmd.anim");
      if (overrideAnim != null && !overrideAnim.isEmpty()) {
         this.animationPath.setValue(overrideAnim);
      }

   }

   private net.minecraft.client.entity.EntityOtherPlayerMP fakeOther = null;

   public void spawnFakeOtherPlayer() {
      net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();

      if (mc.theWorld == null || mc.thePlayer == null || this.fakeOther != null) {
         return;
      }

      try {
         net.minecraft.entity.player.EntityPlayer sp = mc.thePlayer;
         net.minecraft.client.entity.EntityOtherPlayerMP other =
               new net.minecraft.client.entity.EntityOtherPlayerMP(mc.theWorld,
                     new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "MmdBot"));
         other.setPosition(sp.posX + 2.0D, sp.posY, sp.posZ);
         other.rotationYaw = sp.rotationYaw + 180.0F;
         mc.theWorld.addEntityToWorld(-7777, other);
         this.fakeOther = other;
         System.out.println("[MMD] fake other player spawned at " + other.posX + "," + other.posY + "," + other.posZ);
      } catch (Throwable throwable) {
         System.out.println("[MMD] fake other player failed: " + throwable);
      }
   }

   @Override
   public void onClientInit() {
      this.refreshModelOptions();

      if (Boolean.getBoolean("nekoaug.debug.other")) {
         final net.nekoaug.modules.client.MmdPlayerModel self = this;
         Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
               try {
                  Thread.sleep(7000L);
               } catch (InterruptedException interruptedException) {
                  return;
               }

               net.minecraft.client.Minecraft.getMinecraft().addScheduledTask(new Runnable() {
                  @Override
                  public void run() {
                     try {
                        self.spawnFakeOtherPlayer();
                     } catch (Throwable throwable) {
                        System.out.println("[MMD] fake other player task failed: " + throwable);
                     }
                  }
               });
            }
         }, "NekoDebug-OtherPlayer");
         thread.setDaemon(true);
         thread.start();
      }

      if (Boolean.getBoolean("nekoaug.mmd.autoload")) {
         this.setToggled(true);
      }
      if (Boolean.getBoolean("nekoaug.debug.world")) {
         Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
               try {
                  Thread.sleep(5000L);
               } catch (InterruptedException interruptedException) {
                  return;
               }

               final Minecraft minecraft = Minecraft.getMinecraft();
               minecraft.addScheduledTask(new Runnable() {
                  @Override
                  public void run() {
                     try {
                        minecraft.launchIntegratedServer("NekoTest", "NekoTest", new net.minecraft.world.WorldSettings(1234L, net.minecraft.world.WorldSettings.GameType.CREATIVE, false, false, net.minecraft.world.WorldType.FLAT));
                        System.out.println("[NekoDebug] launching flat test world");
                     } catch (Throwable throwable) {
                        System.out.println("[NekoDebug] world launch failed: " + throwable);
                     }
                  }
               });

               for (int i = 0; i < 14; i++) {
                  try {
                     Thread.sleep(1000L);
                  } catch (InterruptedException interruptedException) {
                     return;
                  }

                  minecraft.addScheduledTask(new Runnable() {
                     @Override
                     public void run() {
                        minecraft.gameSettings.thirdPersonView = 1;
                        minecraft.gameSettings.pauseOnLostFocus = false;
                     }
                  });
               }

               System.out.println("[NekoDebug] third person enabled");

               for (int i = 0; i < 24; i++) {
                  final int variantIndex = i;
                  minecraft.addScheduledTask(new Runnable() {
                     @Override
                     public void run() {
                        try {
                           net.nekoaug.mmd.MmdHandItem.setVariant(5);
                           try {
                              if (minecraft.theWorld != null) {
                                 minecraft.theWorld.setWorldTime(6000L);
                              }

                              // The client world time is resynced from the server every tick, so
                              // force noon on the integrated server as well.
                              if (minecraft.getIntegratedServer() != null
                                    && minecraft.getIntegratedServer().worldServers != null
                                    && minecraft.getIntegratedServer().worldServers.length > 0) {
                                 minecraft.getIntegratedServer().worldServers[0].setWorldTime(6000L);
                              }
                           } catch (Throwable throwable) {
                              System.out.println("[NekoDebug] set time failed: " + throwable);
                           }
                           System.out.println("[NekoDebug] item variant " + net.nekoaug.mmd.MmdHandItem.getVariant());

                           if (Minecraft.getMinecraft().currentScreen != null) {
                              Minecraft.getMinecraft().displayGuiScreen((net.minecraft.client.gui.GuiScreen)null);
                           }

                           Minecraft.getMinecraft().setIngameFocus();
                           net.minecraft.util.ScreenShotHelper.saveScreenshotAsync(
                                 Minecraft.getMinecraft().mcDataDir,
                                 Minecraft.getMinecraft().displayWidth,
                                 Minecraft.getMinecraft().displayHeight,
                                 Minecraft.getMinecraft().getFramebuffer());
                           System.out.println("[NekoDebug] screenshot saved");
                        } catch (Throwable throwable) {
                           System.out.println("[NekoDebug] screenshot failed: " + throwable);
                        }
                     }
                  });

                  try {
                     Thread.sleep(2000L);
                  } catch (InterruptedException interruptedException) {
                     return;
                  }
               }
            }
         }, "NekoDebug-World");
         thread.setDaemon(true);
         thread.start();
      }
      if (Boolean.getBoolean("nekoaug.filesetting.selftest")) {
         Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
               try {
                  Thread.sleep(6000L);
               } catch (InterruptedException interruptedException) {
                  return;
               }

               final MmdPlayerModel module = MmdPlayerModel.this;
               Runnable task = new Runnable() {
                  @Override
                  public void run() {
                     System.out.println("[NekoAug] filesetting self-test: opening picker");
                     module.modelPath.openPicker();
                  }
               };

               try {
                  Minecraft minecraft = Minecraft.getMinecraft();
                  if (minecraft != null) {
                     minecraft.addScheduledTask(task);
                     return;
                  }
               } catch (Throwable throwable) {
                  ;
               }

               task.run();
            }
         }, "NekoAug-FileSettingSelfTest");
         thread.setDaemon(true);
         thread.start();
      }
   }


   private static final String[] EMPTY_MODELS = new String[]{"(none)"};

   public static java.io.File modelRoot() {
      String override = System.getProperty("nekoaug.mmd.modeldir");
      if (override != null && !override.trim().isEmpty()) {
         return new java.io.File(override.trim());
      }

      java.io.File base = null;
      try {
         net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getMinecraft();
         if (minecraft != null && minecraft.mcDataDir != null) {
            base = minecraft.mcDataDir;
         }
      } catch (Throwable throwable) {
         ;
      }

      if (base == null) {
         return new java.io.File("nekoaug/mmd/model");
      }

      java.io.File[] candidates = new java.io.File[]{
         new java.io.File(base, "nekoaug/mmd/model"),
         new java.io.File(base, "NekoAug/nekoaug/mmd/model"),
         new java.io.File(base, "mmd/model")
      };

      for (int i = 0; i < candidates.length; i++) {
         if (candidates[i].isDirectory()) {
            return candidates[i];
         }
      }

      return candidates[0];
   }

   private static java.io.File firstPmx(java.io.File dir, int depth) {
      if (dir == null || !dir.isDirectory() || depth < 0) {
         return null;
      }

      java.io.File[] children = dir.listFiles();
      if (children == null) {
         return null;
      }

      for (int i = 0; i < children.length; i++) {
         if (children[i].isFile() && children[i].getName().toLowerCase(java.util.Locale.ROOT).endsWith(".pmx")) {
            return children[i];
         }
      }

      for (int i = 0; i < children.length; i++) {
         if (children[i].isDirectory()) {
            java.io.File found = firstPmx(children[i], depth - 1);
            if (found != null) {
               return found;
            }
         }
      }

      return null;
   }

   /** Model names are folder names (or bare .pmx files) found under modelRoot(). */
   public static String[] discoverModels() {
      java.util.List<String> names = new java.util.ArrayList<String>();
      java.io.File root = modelRoot();
      java.io.File[] children = root.isDirectory() ? root.listFiles() : null;

      if (children != null) {
         java.util.Arrays.sort(children);

         for (int i = 0; i < children.length; i++) {
            if (children[i].isDirectory() && firstPmx(children[i], 2) != null) {
               names.add(children[i].getName());
            } else if (children[i].isFile()
                  && children[i].getName().toLowerCase(java.util.Locale.ROOT).endsWith(".pmx")) {
               names.add(children[i].getName());
            }
         }
      }

      return names.isEmpty() ? EMPTY_MODELS : names.toArray(new String[names.size()]);
   }

   /** Resolves a discovered model name (folder or file) to the actual .pmx path. */
   public static String resolveModel(String name) {
      if (name == null || name.trim().isEmpty() || "(none)".equals(name)) {
         return "";
      }

      java.io.File root = modelRoot();
      java.io.File direct = new java.io.File(root, name);

      if (direct.isFile()) {
         return direct.getAbsolutePath();
      }

      if (direct.isDirectory()) {
         java.io.File pmx = firstPmx(direct, 2);
         if (pmx != null) {
            return pmx.getAbsolutePath();
         }
      }

      return "";
   }

   private String defaultModelPath() {
      try {
         Minecraft minecraft = Minecraft.getMinecraft();
         if (minecraft != null && minecraft.mcDataDir != null) {
            return "";
         }
      } catch (Throwable throwable) {
         ;
      }

      return "";
   }

   @Override
   public void onEnable() {
      this.reload();
   }

   @Override
   public void onDisable() {
      MmdManager.INSTANCE.unload();
   }

   /**
    * System-property overrides exist for automated verification: the persisted module config is
    * applied after construction, so -Dnekoaug.mmd.force is what keeps a forced model/anim pair
    * from being replaced by whatever the user last picked in the GUI.
    */
   private boolean applyForcedPaths() {
      if (!Boolean.getBoolean("nekoaug.mmd.force")) {
         return false;
      }

      String forcedModel = System.getProperty("nekoaug.mmd.model");
      String forcedAnim = System.getProperty("nekoaug.mmd.anim");

      if (forcedModel == null || forcedModel.isEmpty()) {
         return false;
      }

      this.modelPath.setValue(forcedModel);

      if (forcedAnim != null) {
         this.animationPath.setValue(forcedAnim);
      }

      System.out.println("[MMD] forced model=" + forcedModel + " anim=" + forcedAnim);
      return true;
   }

   private void refreshModelOptions() {
      String[] names = discoverModels();
      this.modelSelect.setOptions(names);
      String selected = this.modelSelect.getSelectedValue();

      if (selected == null || selected.trim().isEmpty() || !java.util.Arrays.asList(names).contains(selected)) {
         if (names.length > 0) {
            this.modelSelect.setSelectedValue(names[0]);
         }
      }

      System.out.println("[MMD] model root=" + modelRoot().getAbsolutePath() + " models="
            + java.util.Arrays.toString(names) + " selected=" + this.modelSelect.getSelectedValue());
   }

   /** ModelPath (manual pick) wins, then the discovered model list, then the first model found. */
   private String resolveModelPath() {
      String manual = this.modelPath.getValue();

      if (manual != null && !manual.trim().isEmpty()) {
         java.io.File file = new java.io.File(manual.trim());
         if (file.isFile()) {
            return file.getAbsolutePath();
         }

         System.out.println("[MMD] manual model path missing, falling back to model list: " + manual);
      }

      String byName = resolveModel(this.modelSelect.getSelectedValue());
      if (!byName.isEmpty()) {
         return byName;
      }

      String[] names = discoverModels();
      for (int i = 0; i < names.length; i++) {
         String resolved = resolveModel(names[i]);
         if (!resolved.isEmpty()) {
            this.modelSelect.setSelectedValue(names[i]);
            return resolved;
         }
      }

      return "";
   }

   public boolean reload() {
      this.applyForcedPaths();
      MmdManager mmdmanager = MmdManager.INSTANCE;
      mmdmanager.setScale((float)this.modelScale.getValue());
      mmdmanager.offsetY = (float)this.offsetY.getValue();
      mmdmanager.speed = (float)this.animationSpeed.getValue();
      mmdmanager.loop = this.loopAnimation.getValue();
      String model = this.resolveModelPath();

      if (model.isEmpty()) {
         System.out.println("[MMD] no model selected, model root=" + modelRoot().getAbsolutePath());
         return false;
      }

      boolean flag = mmdmanager.loadFromPaths(model, this.animationPath.getValue());
      System.out.println("[MMD] reload " + (flag ? "ok" : "failed") + ": " + mmdmanager.getStatus());
      return flag;
   }

   @Override
   public void updateEventSubscriptions() {
   }
}
