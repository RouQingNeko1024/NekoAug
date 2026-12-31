package net.nekoaug.modules.render;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.render.cape.WaveyCapeSimulationManager;
import net.nekoaug.utils.file.DirectoryWatchService;
import net.nekoaug.render.cape.CapeWindMode;
import net.nekoaug.render.cape.CapeMovementMode;
import net.nekoaug.utils.file.ClientFileUtil;
import net.nekoaug.utils.file.DirectoryWatcher;
import net.nekoaug.utils.file.ClientPaths;
import net.nekoaug.settings.ActionSetting;
import net.nekoaug.render.cape.CapeStyle;
import net.nekoaug.render.BufferedImageTextureUtil;
import net.nekoaug.render.cape.WaveyCapeConfig;
import net.nekoaug.NekoAug;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.StringValue;
import net.nekoaug.settings.DoubleValue;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.ResourceLocation;
import net.optifine.player.CapeUtils;

public class CustomCape extends Module implements TickListener {
   private final String customCapesDir;
   public final StringValue type;
   public final StringValue labyModCapes;
   public final ActionSetting openFolder;
   public final StringValue mojangCapes;
   public final BooleanValue capePhysics;
   public final StringValue style;
   public final StringValue movement;
   public final StringValue wind;
   public final DoubleValue gravity;
   public final DoubleValue heightMultiplier;
   public final HashMap customCapeTextures;
   public final HashMap mojangCapeResources;
   private final java.util.Map<String, File> capeFiles = new LinkedHashMap();

   public CustomCape() {
       super("CustomCape", "KundenspezifischeKap", new Color(235, 146, 52), Categorys.RENDER);
      this.customCapesDir = ClientPaths.CLIENT_DIR + File.separator + "customcapes";
      this.type = new StringValue(this, "Type", "LabyMod", new String[]{"Mojang", "LabyMod"});
      this.labyModCapes = (StringValue)new StringValue(this, "LabyModCapes", "nekoaug", new String[0]).withVisibility(() -> this.isLabyModCapesVisible());
      this.openFolder = (ActionSetting)new ActionSetting(this, "OpenFolder", () -> this.openCustomCapesFolder()).withVisibility(() -> this.isOpenFolderVisible());
      StringValue booleansSetting2 = new StringValue(this, "MojangCapes", "Migrator", new String[0]);
      SettingVisibilityCondition condition3 = () -> {
         return this.type.getSelectedValue().equals("Mojang");
      };
      this.mojangCapes = (StringValue)booleansSetting2.withVisibility(condition3);
      this.capePhysics = new BooleanValue(this, "CapePhysics", true);
      StringValue booleansSetting3 = new StringValue(this, "Style", "Smooth", new String[]{"Smooth", "Blocky"});
      BooleanValue capePhysics2 = this.capePhysics;
      this.capePhysics.getClass();
      BooleanValue booleanValue = capePhysics2;
      this.style = (StringValue)booleansSetting3.withVisibility(() -> booleanValue.getValue());
      StringValue booleansSetting4 = new StringValue(this, "Movement", "Simulation", new String[]{"Simulation", "Vanilla"});
      capePhysics2 = this.capePhysics;
      this.capePhysics.getClass();
      BooleanValue booleanValue2 = capePhysics2;
      this.movement = (StringValue)booleansSetting4.withVisibility(() -> booleanValue2.getValue());
      StringValue booleansSetting5 = new StringValue(this, "Wind", "None", new String[]{"None", "Waves"});
      capePhysics2 = this.capePhysics;
      this.capePhysics.getClass();
      BooleanValue booleanValue3 = capePhysics2;
      this.wind = (StringValue)booleansSetting5.withVisibility(() -> booleanValue3.getValue());
      DoubleValue stringValue = new DoubleValue(this, "Gravity", 25.0, 5.0, 32.0, 0);
      SettingVisibilityCondition condition7 = () -> {
         return this.capePhysics.getValue() && this.movement.getSelectedValue().equals("Simulation");
      };
      this.gravity = stringValue.visibleWhen(condition7);
      this.heightMultiplier = new DoubleValue(this, "HeightMultiplier", 6.0, 4.0, 16.0, 0).visibleWhen(() -> this.isHeightMultiplierVisible());
      this.customCapeTextures = new HashMap();
      this.mojangCapeResources = new HashMap();
      ClientFileUtil.ensureDirectory(this.customCapesDir);
      String str = NekoAug.getInstance().getName().toLowerCase() + "/customcapes";
      String[] builtinCapes = new String[]{
         "Sky.png", "nekoaug.png", "nekoaugAmethyst.png", "nekoaugCandy.png", "nekoaugClassic.png",
         "nekoaugMagic.png", "nekoaugMagma.png", "nekoaugMango.png", "nekoaugRose.png", "nekoaugTitanium.png",
         "Ejected.png", "BlurSky.png", "BlurSky2.png", "HorizonSunset by Xolitey.png", "NightCity.png",
         "Pepe.png", "Pineapples.png", "Rose.png", "Esound.png", "Dog.png",
         "nekoaugLightBlue.png", "GigachadSound.png", "NoobiiHome.png", "GommeHD.png", "Seal.png",
         "Questionmark.png", "Creeper.png", "Karhu.png", "Moon.png", "Astolfo.png",
         "Astolfotrap.png", "AstolfoBeta.png", "AstolfoBeta2.png", "E.png", "Grim.png", "Otter.png"
      };
      for (String builtin : builtinCapes) {
         ClientFileUtil.extractResource("assets/nekoaug/cape/" + builtin, str, false);
      }

      // Only list the files here; PNG decoding and GL texture upload are deferred
      // to the first time a cape is actually rendered (was ~1.5s at startup).
      this.scanCapeFiles();
      this.updateCustomCapeOptions();
      this.loadMojangCapes();
      DirectoryWatcher directoryWatcher = DirectoryWatchService.watch(this.customCapesDir);
      directoryWatcher = directoryWatcher.onCreate(obj -> this.onCapeFileChanged((Path)obj));
      directoryWatcher = directoryWatcher.onModify(obj2 -> this.onCapeFileChanged((Path)obj2));
      directoryWatcher.onDelete(obj3 -> this.onCapeFileDeleted((Path)obj3)).register();
   }

   @Override
   public void onEnable() {
      if (mc.thePlayer != null && mc.thePlayer.getPlayerInfo() != null) {
         mc.thePlayer.getPlayerInfo().playerTexturesLoaded = false;
         mc.thePlayer.getPlayerInfo().loadPlayerTextures();
      }
   }

   @Override
   public void onDisable() {
      if (mc.thePlayer != null && mc.thePlayer.getPlayerInfo() != null) {
         mc.thePlayer.getPlayerInfo().playerTexturesLoaded = false;
         mc.thePlayer.getPlayerInfo().loadPlayerTextures();
      }

      WaveyCapeSimulationManager.getWaveyCapeSimulationManager().clearAll();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)40);
   }

   @Override
   public void onTick3() {
      this.syncWaveyCapeConfig();
      if (mc.thePlayer != null && this.movement.getSelectedValue().equals("Simulation")) {
         WaveyCapeSimulationManager.getWaveyCapeSimulationManager().tickPlayer(mc.thePlayer);
      }
   }

   private void syncWaveyCapeConfig() {
      WaveyCapeConfig config = WaveyCapeSimulationManager.getWaveyCapeSimulationManager().getConfig();
      config.capeStyle = this.style.getSelectedValue().equals("Smooth") ? CapeStyle.SMOOTH : CapeStyle.BLOCKY;
      config.capeMovement = this.movement.getSelectedValue().equals("Simulation") ? CapeMovementMode.BASIC_SIMULATION : CapeMovementMode.VANILLA;
      config.windMode = this.wind.getSelectedValue().equals("Waves") ? CapeWindMode.WAVES : CapeWindMode.NONE;
      config.gravity = (int)this.gravity.getValue();
      config.heightMultiplier = (int)this.heightMultiplier.getValue();
   }

   public WaveyCapeConfig getWaveyCapeConfig() {
      this.syncWaveyCapeConfig();
      return WaveyCapeSimulationManager.getWaveyCapeSimulationManager().getConfig();
   }

   public void loadMojangCapes() {
      java.util.ArrayList list = new java.util.ArrayList();
      String str = "cape/mojang/";
      List list2 = Arrays.asList(
         "Birthday.png",
         "Cobalt.png",
         "dB.png",
         "Migrator.png",
         "MillionthCustomer.png",
         "MineCon2011.png",
         "MineCon2012.png",
         "MineCon2013.png",
         "MineCon2015.png",
         "MineCon2016.png",
         "Mojang.png",
         "MojangClassic.png",
         "MojangStudios.png",
         "MojiraModerator.png",
         "Prismarine.png",
         "RealmsMapmaker.png",
         "Scrolls.png",
         "Snowman.png",
         "Spade.png",
         "Translator.png",
         "Translator(Chinese).png",
         "Translator(Japanese).png",
         "Turtle.png",
         "Valentine.png",
         "Vanilla.png",
         "Founders.png",
         "MCExperience.png",
         "15Year.png",
         "Bacon.png",
         "CherryBlossom.png",
         "Eyeblossom.png",
         "Frog.png",
         "Home.png",
         "MCChampionship.png",
         "Menace.png",
         "NewYears.png",
         "Oxeye.png",
         "Snail.png",
         "Sniffer.png",
         "TikTok.png",
         "Twitch.png",
         "Xmas.png",
         "Yearn.png"
      );
      this.mojangCapeResources.clear();

      for (String str2 : (Iterable<String>)(list2)) {
         String[] strings = str2.split("\\.");
         String str3 = str2.replace("." + strings[strings.length - 1], "");
         this.mojangCapeResources.put(str3, new ResourceLocation("nekoaug", str + str2));
         list.add(str3);
      }

      boolean flag = false;
      String[] strings2 = new String[list.size()];

      for (int i = 0; i < strings2.length; i++) {
         String str4 = (String)list.get(i);
         strings2[i] = str4;
         if (this.mojangCapes.getSelectedValue().equals(str4)) {
            flag = true;
         }
      }

      if (!flag) {
         String str5 = strings2[0];
         this.mojangCapes.setSelectedValue(str5);
      }

      this.mojangCapes.setOptions(strings2);
   }

   public void loadCustomCapes() {
      this.scanCapeFiles();
      this.customCapeTextures.keySet().removeIf(obj -> !this.capeFiles.containsKey(obj));
      this.updateCustomCapeOptions();
   }

   private void scanCapeFiles() {
      java.util.Map<String, File> found = new HashMap();
      File[] files = new File(this.customCapesDir).listFiles();
      if (files != null) {
         for (File file : files) {
            String name = file.getName();
            if (file.isFile() && name.endsWith(".png") && name.length() > 4) {
               found.put(name.substring(0, name.length() - 4), file);
            }
         }
      }

      this.capeFiles.clear();
      this.capeFiles.putAll(found);
   }

   private void loadCapeFile(File file) {
      String name = file.getName();
      if (!name.endsWith(".png") || name.length() <= 4) {
         return;
      }

      String key = name.substring(0, name.length() - 4);
      this.capeFiles.put(key, file);
      this.customCapeTextures.remove(key);
   }

   private int decodeCapeTexture(File file) {
      try {
         java.awt.image.BufferedImage image = ImageIO.read(file.getAbsoluteFile());
         if (image == null) {
            return 0;
         }

         return BufferedImageTextureUtil.uploadTexture(CapeUtils.parseCape(image));
      } catch (IOException e) {
         e.printStackTrace();
         return 0;
      } catch (RuntimeException e) {
         return 0;
      }
   }

   public int getCapeTextureId(String name) {
      if (name == null) {
         return 0;
      }

      Object cached = this.customCapeTextures.get(name);
      if (cached instanceof Integer) {
         return (Integer)cached;
      }

      File file = this.capeFiles.get(name);
      if (file == null || !file.isFile()) {
         return 0;
      }

      int texture = this.decodeCapeTexture(file);
      if (texture != 0) {
         this.customCapeTextures.put(name, texture);
      }

      return texture;
   }

   private void updateCustomCapeOptions() {
      if (!this.capeFiles.keySet().stream().anyMatch(obj -> this.isSelectedCustomCape((String)obj)) && !this.capeFiles.isEmpty()) {
         String fallback = this.capeFiles.containsKey("nekoaug") ? "nekoaug" : this.capeFiles.keySet().stream().sorted(Comparator.comparing(String::toLowerCase)).findFirst().get();
         this.labyModCapes.setSelectedValue(fallback);
      }

      StringValue labyModCapes3 = this.labyModCapes;
      String[] strings = this.capeFiles.keySet().stream().sorted(Comparator.comparing(String::toLowerCase)).toArray(String[]::new);
      labyModCapes3.setOptions(strings);
   }

   private boolean isSelectedCustomCape(String str) {
      return this.labyModCapes.getSelectedValue().equals(str);
   }

   private void onCapeFileChanged(Path path) {
      this.loadCapeFile(path.toFile());
      this.updateCustomCapeOptions();
   }

   private void onCapeFileDeleted(Path path) {
      String name = path.toFile().getName();
      if (name.endsWith(".png")) {
         String key = name.substring(0, name.length() - 4);
         this.capeFiles.remove(key);
         Object old = this.customCapeTextures.remove(key);
         if (old instanceof Integer && (Integer)old != 0) {
            net.minecraft.client.renderer.GlStateManager.deleteTexture((Integer)old);
         }

         this.updateCustomCapeOptions();
      }
   }

   private boolean isHeightMultiplierVisible() {
      return this.capePhysics.getValue() && this.movement.getSelectedValue().equals("Simulation");
   }

   private boolean isOpenFolderVisible() {
      return this.type.getSelectedValue().equals("LabyMod");
   }

   private void openCustomCapesFolder() {
      ClientFileUtil.openFolder(this.customCapesDir);
   }

   private boolean isLabyModCapesVisible() {
      return this.type.getSelectedValue().equals("LabyMod");
   }

}
