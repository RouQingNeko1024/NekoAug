package net.nekoaug.modules.movement;

import com.google.gson.JsonObject;
import java.awt.Color;
import java.io.File;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.EventPacket;
import net.nekoaug.utils.file.DirectoryWatchService;
import net.nekoaug.events.EventMove;
import net.nekoaug.modules.modes.speed.StrafeSpeedMode;
import net.nekoaug.modules.modes.speed.OldNCPSpeedMode;
import net.nekoaug.events.listeners.MotionListener;
import net.nekoaug.modules.modes.speed.VulcanHopSpeedMode;
import net.nekoaug.modules.modes.speed.VBhopSpeedMode;
import net.nekoaug.utils.file.ClientFileUtil;
import net.nekoaug.modules.modes.speed.OldMinemoraSpeedMode;
import net.nekoaug.modules.modes.speed.SentrySpeedMode;
import net.nekoaug.modules.modes.speed.VerusSpeedMode;
import net.nekoaug.modules.modes.speed.MotionSpeedMode;
import net.nekoaug.modules.modes.speed.VerusLowHopSpeedMode;
import net.nekoaug.modules.modes.speed.MatrixSpeedMode;
import net.nekoaug.utils.file.DirectoryWatcher;
import net.nekoaug.modules.modes.speed.VulcanYPortSpeedMode;
import net.nekoaug.modules.modes.speed.OldMineplexSpeedMode;
import net.nekoaug.modules.modes.speed.OldMatrixSpeedMode;
import net.nekoaug.modules.modes.speed.VOnGroundSpeedMode;
import net.nekoaug.modules.modes.speed.VulcanLowHopSpeedMode;
import net.nekoaug.modules.modes.speed.TimeManipulationSpeedMode;
import net.nekoaug.modules.modes.speed.VulcanOnGroundSpeedMode;
import net.nekoaug.utils.file.ClientPaths;
import net.nekoaug.settings.Setting;
import net.nekoaug.events.EventPacketDelay;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.events.listeners.MoveListener;
import net.nekoaug.events.listeners.TimerListener;
import net.nekoaug.events.listeners.PacketDelayListener;
import net.nekoaug.events.listeners.MoveEntityListener;
import net.nekoaug.utils.world.BlockUtil;
import net.nekoaug.events.listeners.MoveInputListener;
import net.nekoaug.events.listeners.AIMoveSpeedListener;
import net.nekoaug.events.EventTimer;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.config.FeatureListJsonCodec;
import net.nekoaug.events.EventAIMoveSpeed;
import net.nekoaug.NekoAug;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.utils.UnaryFunction;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.modules.modes.speed.FortyFiveDegreeSpeedMode;
import net.nekoaug.modules.modes.speed.SpeedMode;
import net.nekoaug.modules.modes.speed.DojoSpeedMode;
import net.nekoaug.modules.modes.speed.EntitySpeedMode;
import net.nekoaug.modules.modes.speed.MotionModifierSpeedMode;
import net.nekoaug.modules.modes.speed.KarhuSpeedMode;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.modules.modes.speed.IntaveSpeedMode;
import net.nekoaug.modules.modes.speed.OldHypixelSpeedMode;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.modules.modes.speed.CubeCraftSpeedMode;
import net.nekoaug.modules.modes.speed.InteractSpeedMode;
import net.nekoaug.modules.modes.speed.LegitHopSpeedMode;
import net.nekoaug.events.EventMotion;
import net.nekoaug.modules.modes.speed.AACHop3313SpeedMode;
import net.nekoaug.modules.modes.speed.AACHop350SpeedMode;
import net.nekoaug.modules.modes.speed.AACHop4SpeedMode;
import net.nekoaug.modules.modes.speed.AACHop5SpeedMode;
import net.nekoaug.modules.modes.speed.BlocksMCHopSpeedMode;
import net.nekoaug.modules.modes.speed.BlocksMCSpeedMode;
import net.nekoaug.modules.modes.speed.BoostSpeedMode;
import net.nekoaug.modules.modes.speed.FrameSpeedMode;
import net.nekoaug.modules.modes.speed.GrimBHopSpeedMode;
import net.nekoaug.modules.modes.speed.GrimLowHopSpeedMode;
import net.nekoaug.modules.modes.speed.HylexGroundSpeedMode;
import net.nekoaug.modules.modes.speed.HylexLowHopSpeedMode;
import net.nekoaug.modules.modes.speed.HypixelHopSpeedMode;
import net.nekoaug.modules.modes.speed.HypixelLowHopSpeedMode;
import net.nekoaug.modules.modes.speed.IntaveHop14SpeedMode;
import net.nekoaug.modules.modes.speed.IntaveTimer14SpeedMode;
import net.nekoaug.modules.modes.speed.LatestVerusHopSpeedMode;
import net.nekoaug.modules.modes.speed.MatrixSlowHopSpeedMode;
import net.nekoaug.modules.modes.speed.MiJumpSpeedMode;
import net.nekoaug.modules.modes.speed.NCPBHopSpeedMode;
import net.nekoaug.modules.modes.speed.NCPYPortSpeedMode;
import net.nekoaug.modules.modes.speed.OldMatrixHopSpeedMode;
import net.nekoaug.modules.modes.speed.OnGroundSpeedMode;
import net.nekoaug.modules.modes.speed.PolarSpeedMode;
import net.nekoaug.modules.modes.speed.SNCPBHopSpeedMode;
import net.nekoaug.modules.modes.speed.SentinelSpeedMode;
import net.nekoaug.modules.modes.speed.SlowHopSpeedMode;
import net.nekoaug.modules.modes.speed.SpartanYPortSpeedMode;
import net.nekoaug.modules.modes.speed.SpectreBHopSpeedMode;
import net.nekoaug.modules.modes.speed.SpectreLowHopSpeedMode;
import net.nekoaug.modules.modes.speed.SpectreOnGroundSpeedMode;
import net.nekoaug.modules.modes.speed.TeleportCubeCraftSpeedMode;
import net.nekoaug.modules.modes.speed.UNCPHopNewSpeedMode;
import net.nekoaug.modules.modes.speed.UNCPHopSpeedMode;
import net.nekoaug.modules.modes.speed.VerusFHopSpeedMode;
import net.nekoaug.modules.modes.speed.VerusHopSpeedMode;
import net.nekoaug.modules.modes.speed.VulcanGround288SpeedMode;
import net.nekoaug.modules.modes.speed.Matrix2SpeedMode;
import net.nekoaug.modules.modes.speed.Matrix3SpeedMode;
import net.nekoaug.modules.modes.speed.MatrixHighHopSpeedMode;
import net.nekoaug.modules.modes.speed.PolarSkidSpeedMode;
import net.nekoaug.modules.modes.speed.NCPFHopSpeedMode;
import net.nekoaug.modules.modes.speed.NCPHopSpeedMode;
import net.nekoaug.modules.modes.speed.MatrixHopSpeedMode;
import net.nekoaug.modules.modes.speed.MatrixSpeedsSpeedMode;
import net.nekoaug.modules.modes.speed.VerusLowHopNewSpeedMode;
import net.nekoaug.modules.modes.speed.VerusSpeedsSpeedMode;
import net.nekoaug.modules.modes.speed.VulcanSpeedsSpeedMode;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.StringValue;
import net.nekoaug.settings.DoubleValue;

public class Speed
   extends Module
   implements AIMoveSpeedListener,
   MoveListener,
   TickListener,
   MoveEntityListener,
   MoveInputListener,
   UpdateListener,
   MotionListener,
   PacketListener,
   TimerListener,
   PacketDelayListener {
   public final StringValue mode;
   public final DoubleValue vanillaSpeed;
   public final DoubleValue dojoSpeed;
   public final DoubleValue height;
   public final BooleanValue damageBoost;
   public final DoubleValue dmgSpeed;
   public final BooleanValue strafe;
   public final DoubleValue timeManipulationTimer;
   public final DoubleValue timeManipulationTPTicks;
   public final DoubleValue interactSpeed;
   public final BooleanValue mouseSensi;
   public final BooleanValue autoJump;
   public final BooleanValue onlyWhileMove;
   public final BooleanValue allDirectionSprint;
   public final DoubleValue additionalSpeed;
   public final BooleanValue correctMovement;
   public final BooleanValue notWhileInCobweb;
   public final BooleanValue notWhileInWater;
   public final StringValue matrixSpeed;
   public final BooleanValue matrixGroundStrafe;
   public final BooleanValue matrixVeloBoostValue;
   public final BooleanValue matrixTimerBoostValue;
   public final BooleanValue matrixUsePreMotion;
   public final StringValue verusSpeed;
   public final DoubleValue verusYPortspeedValue;
   public final DoubleValue verusYPort2speedValue;
   public final StringValue vulcanMode;
   public final DoubleValue vulcanBoostDelay;
   public final BooleanValue vulcanGroundBoost;
   public final BooleanValue matrixLowHop;
   public final DoubleValue extraGroundBoost;
   private final HashMap modesByName;
   private final HashMap builtinModes;
   private final String customModesDir;
   private final VOnGroundSpeedMode vOnGroundSpeedMode;
   private static final FeatureListJsonCodec JSON_CODEC = new FeatureListJsonCodec();
   private AtomicBoolean suppressedByEnvironment;

   public Speed() {
       super("Speed", "Schnell", new Color(74, 133, 93), Categorys.MOVEMENT);
      this.mode = new StringValue(this, "Mode", "VBhop", new String[0]);
      this.vanillaSpeed = new DoubleValue(this, "VanillaSpeed", 1.0, 0.0, 10.0, 2).named("Speed").visibleWhen(() -> this.isVanillaSpeedVisible());
      this.dojoSpeed = new DoubleValue(this, "DojoSpeed", 5.0, 1.0, 10.0, 2).visibleWhen(() -> this.isDojoSpeedVisible());
      DoubleValue stringValue4 = new DoubleValue(this, "Height", 1.0, 0.0, 5.0, 2);
      SettingVisibilityCondition condition3 = () -> {
         return this.mode.getSelectedValue().equals("VBhop");
      };
      this.height = stringValue4.visibleWhen(condition3);
      this.damageBoost = (BooleanValue)new BooleanValue(this, "DamageBoost", false).withVisibility(() -> this.isDamageBoostVisible());
      this.dmgSpeed = new DoubleValue(this, "DMGSpeed", 1.0, 0.0, 2.0, 2).visibleWhen(() -> this.isDamageSpeedVisible());
      this.strafe = (BooleanValue)new BooleanValue(this, "Strafe", false).withVisibility(() -> this.isStrafeVisible());
      DoubleValue stringValue7 = new DoubleValue(this, "TimeManipulationTimer", 1.0, 0.0, 10.0, 2).named("TimerSpeed");
      SettingVisibilityCondition condition7 = () -> {
         return this.mode.getSelectedValue().equals("TimeManipulation");
      };
      this.timeManipulationTimer = stringValue7.visibleWhen(condition7);
      this.timeManipulationTPTicks = new DoubleValue(this, "TimeManipulationTPTicks", 0.0, 0.0, 10.0, 0).named("TPTicks").visibleWhen(() -> this.isTimeManipulationTpTicksVisible());
      this.interactSpeed = new DoubleValue(this, "InteractSpeed", 1.0, 1.0, 10.0, 0).visibleWhen(() -> this.isInteractSpeedVisible());
      this.mouseSensi = (BooleanValue)new BooleanValue(this, "MouseSensi", true).withVisibility(() -> this.isMouseSensiVisible());
      this.autoJump = (BooleanValue)new BooleanValue(this, "AutoJump", true).withVisibility(() -> this.isAutoJumpVisible());
      BooleanValue booleanValue5 = new BooleanValue(this, "OnlyWhileMove", true);
      SettingVisibilityCondition condition12 = () -> {
         return this.mode.getSelectedValue().equals("45Degree");
      };
      this.onlyWhileMove = (BooleanValue)booleanValue5.withVisibility(condition12);
      this.allDirectionSprint = (BooleanValue)new BooleanValue(this, "AllDirectionSprint", false).withVisibility(() -> this.isAllDirectionSprintVisible());
      this.additionalSpeed = new DoubleValue(this, "AdditionalSpeed", 0.2, 0.0, 2.0, 4).visibleWhen(() -> this.isAdditionalSpeedVisible());
      this.correctMovement = new BooleanValue(this, "CorrectMovement", true);
      this.notWhileInCobweb = new BooleanValue(this, "NotWhileInCobweb", true);
      this.notWhileInWater = new BooleanValue(this, "NotWhileInWater", true);
      this.matrixSpeed = (StringValue)new StringValue(this, "Matrix-Mode", "MatrixHop2", new String[]{"MatrixHop2", "Matrix6.6.1", "Matrix6.9.2"}).withVisibility(() -> this.isMatrixSpeedVisible());
      this.matrixGroundStrafe = (BooleanValue)new BooleanValue(this, "GroundStrafe-Hop2", false).withVisibility(() -> this.isMatrixSpeedsVisible());
      this.matrixVeloBoostValue = (BooleanValue)new BooleanValue(this, "VelocBoost-6.6.1", true).withVisibility(() -> this.isMatrixSpeedsVisible());
      this.matrixTimerBoostValue = (BooleanValue)new BooleanValue(this, "TimerBoost-6.6.1", false).withVisibility(() -> this.isMatrixSpeedsVisible());
      this.matrixUsePreMotion = (BooleanValue)new BooleanValue(this, "UsePreMotion6.6.1", false).withVisibility(() -> this.isMatrixSpeedsVisible());
      this.verusSpeed = (StringValue)new StringValue(this, "Verus-Mode", "OldHop", new String[]{"OldHop", "Float", "Ground", "YPort", "YPort2"}).withVisibility(() -> this.isVerusSpeedsVisible());
      this.verusYPortspeedValue = new DoubleValue(this, "YPort-Speed", 0.61, 0.1, 1.0, 2).visibleWhen(() -> this.isVerusSpeedsVisible());
      this.verusYPort2speedValue = new DoubleValue(this, "YPort2-Speed", 0.61, 0.1, 1.0, 2).visibleWhen(() -> this.isVerusSpeedsVisible());
      this.vulcanMode = (StringValue)new StringValue(this, "Vulcan-Mode", "LowHop", new String[]{"LowHop", "Hop", "OldGround", "YPort", "YPort2", "LowHop2"}).withVisibility(() -> this.isVulcanSpeedVisible());
      this.vulcanBoostDelay = new DoubleValue(this, "Boost-Delay", 8.0, 2.0, 15.0, 0).visibleWhen(() -> this.isVulcanGroundVisible());
      this.vulcanGroundBoost = (BooleanValue)new BooleanValue(this, "Ground-Boost", true).withVisibility(() -> this.isVulcanGroundVisible());
      this.matrixLowHop = (BooleanValue)new BooleanValue(this, "MatrixLowHop", true).withVisibility(() -> this.isMatrixLowHopVisible());
      this.extraGroundBoost = new DoubleValue(this, "ExtraGroundBoost", 0.2, 0.0, 0.5, 2).visibleWhen(() -> this.isMatrixLowHopVisible());
      this.modesByName = new HashMap();
      this.customModesDir = ClientPaths.CLIENT_DIR + File.separator + "motionmodifier" + File.separator + "speed";
      this.suppressedByEnvironment = new AtomicBoolean(false);
      ClientFileUtil.ensureDirectory(this.customModesDir);
      this.registerMode(this.vOnGroundSpeedMode = new VOnGroundSpeedMode("VOnGround", this));
      this.registerMode(new VBhopSpeedMode("VBhop", this));
      this.registerMode(new OldMineplexSpeedMode("OldMineplex", this));
      this.registerMode(new OldMatrixSpeedMode("OldMatrix", this));
      this.registerMode(new MatrixSpeedMode("Matrix", this));
      this.registerMode(new OldMinemoraSpeedMode("OldMinemora", this));
      this.registerMode(new OldNCPSpeedMode("OldNCP", this));
      this.registerMode(new CubeCraftSpeedMode("CubeCraft", this));
      this.registerMode(new LegitHopSpeedMode("LegitHop", this));
      this.registerMode(new DojoSpeedMode("Dojo", this));
      this.registerMode(new StrafeSpeedMode("Strafe", this));
      this.registerMode(new SentrySpeedMode("Sentry", this));
      this.registerMode(new TimeManipulationSpeedMode("TimeManipulation", this));
      this.registerMode(new OldHypixelSpeedMode("OldHypixel", this));
      this.registerMode(new IntaveSpeedMode("Intave", this));
      this.registerMode(new VulcanLowHopSpeedMode("VulcanLowHop", this));
      this.registerMode(new VulcanOnGroundSpeedMode("VulcanOnground", this));
      this.registerMode(new VulcanYPortSpeedMode("VulcanYPort", this));
      this.registerMode(new VulcanHopSpeedMode("VulcanHop", this));
      this.registerMode(new VerusSpeedMode("Verus", this));
      this.registerMode(new VerusLowHopSpeedMode("VerusLowHop", this));
      this.registerMode(new InteractSpeedMode("Interact", this));
      this.registerMode(new KarhuSpeedMode("Karhu", this));
      this.registerMode(new FortyFiveDegreeSpeedMode("45Degree", this));
      this.registerMode(new EntitySpeedMode("EntitySpeed", this));
      this.registerMode(new MotionSpeedMode("Motion", this));
      this.registerMode(new AACHop3313SpeedMode("AACHop3313", this));
      this.registerMode(new AACHop350SpeedMode("AACHop350", this));
      this.registerMode(new AACHop4SpeedMode("AACHop4", this));
      this.registerMode(new AACHop5SpeedMode("AACHop5", this));
      this.registerMode(new BlocksMCHopSpeedMode("BlocksMCHop", this));
      this.registerMode(new BlocksMCSpeedMode("BlocksMC", this));
      this.registerMode(new BoostSpeedMode("Boost", this));
      this.registerMode(new FrameSpeedMode("Frame", this));
      this.registerMode(new GrimBHopSpeedMode("GrimBHop", this));
      this.registerMode(new GrimLowHopSpeedMode("GrimLowHop", this));
      this.registerMode(new HylexGroundSpeedMode("HylexGround", this));
      this.registerMode(new HylexLowHopSpeedMode("HylexLowHop", this));
      this.registerMode(new HypixelHopSpeedMode("HypixelHop", this));
      this.registerMode(new HypixelLowHopSpeedMode("HypixelLowHop", this));
      this.registerMode(new IntaveHop14SpeedMode("IntaveHop14", this));
      this.registerMode(new IntaveTimer14SpeedMode("IntaveTimer14", this));
      this.registerMode(new LatestVerusHopSpeedMode("LatestVerusHop", this));
      this.registerMode(new MatrixSlowHopSpeedMode("MatrixSlowHop", this));
      this.registerMode(new MiJumpSpeedMode("MiJump", this));
      this.registerMode(new NCPBHopSpeedMode("NCPBHop", this));
      this.registerMode(new NCPYPortSpeedMode("NCPYPort", this));
      this.registerMode(new OldMatrixHopSpeedMode("OldMatrixHop", this));
      this.registerMode(new OnGroundSpeedMode("OnGround", this));
      this.registerMode(new PolarSpeedMode("PolarSpeed", this));
      this.registerMode(new SNCPBHopSpeedMode("SNCPBHop", this));
      this.registerMode(new SentinelSpeedMode("SentinelSpeed", this));
      this.registerMode(new SlowHopSpeedMode("SlowHop", this));
      this.registerMode(new SpartanYPortSpeedMode("SpartanYPort", this));
      this.registerMode(new SpectreBHopSpeedMode("SpectreBHop", this));
      this.registerMode(new SpectreLowHopSpeedMode("SpectreLowHop", this));
      this.registerMode(new SpectreOnGroundSpeedMode("SpectreOnGround", this));
      this.registerMode(new TeleportCubeCraftSpeedMode("TeleportCubeCraft", this));
      this.registerMode(new UNCPHopNewSpeedMode("UNCPHopNew", this));
      this.registerMode(new UNCPHopSpeedMode("UNCPHop", this));
      this.registerMode(new VerusFHopSpeedMode("VerusFHop", this));
      this.registerMode(new VerusHopSpeedMode("VerusHop", this));
      this.registerMode(new VulcanGround288SpeedMode("VulcanGround288", this));
      this.registerMode(new Matrix2SpeedMode("Matrix2", this));
      this.registerMode(new Matrix3SpeedMode("Matrix3", this));
      this.registerMode(new MatrixHighHopSpeedMode("MatrixHighHop", this));
      this.registerMode(new PolarSkidSpeedMode("Polar", this));
      this.registerMode(new NCPFHopSpeedMode("NCPFHop", this));
      this.registerMode(new NCPHopSpeedMode("NCPHop", this));
      this.registerMode(new MatrixHopSpeedMode("MatrixHop", this));
      this.registerMode(new MatrixSpeedsSpeedMode("MatrixSpeeds", this));
      this.registerMode(new VerusLowHopNewSpeedMode("VerusLowHopNew", this));
      this.registerMode(new VerusSpeedsSpeedMode("VerusSpeeds", this));
      this.registerMode(new VulcanSpeedsSpeedMode("Vulcan", this));
      NekoAug.getInstance().getClass();
      this.builtinModes = new HashMap(this.modesByName);
      this.reloadCustomModes();
      DirectoryWatcher directoryWatcher = DirectoryWatchService.watch(this.customModesDir);
      directoryWatcher = directoryWatcher.onCreate(obj -> this.onCustomModeCreated((Path)obj));
      Consumer consumer2 = obj2 -> {
         this.loadCustomModeFile(((Path)obj2).toFile());
         this.syncModeSettingOptions();
      };
      directoryWatcher = directoryWatcher.onModify(consumer2);
      Consumer consumer3 = obj3 -> {
         String name2 = ((Path)obj3).toFile().getName();
         if (name2.endsWith(".json")) {
            String str4 = name2.substring(0, name2.length() - 5);
            this.modesByName.remove(str4);
            this.syncModeSettingOptions();
         }
      };
      directoryWatcher.onDelete(consumer3).register();
   }

   @Override
   public void onEnable() {
      mc.getTimer().timerSpeed = 1.0F;
      if (mc.thePlayer != null) {
         mc.thePlayer.setSpeedInAir(0.02F);
         mc.thePlayer.setSpeedOnGround(0.1F);
         mc.thePlayer.stepHeight = 0.6F;
      }

      this.getActiveMode().onEnable();
   }

   @Override
   public void onDisable() {
      mc.getTimer().timerSpeed = 1.0F;
      if (mc.thePlayer != null) {
         mc.thePlayer.setSpeedInAir(0.02F);
         mc.thePlayer.setSpeedOnGround(0.1F);
      }

      this.getActiveMode().onDisable();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)0, (byte)1);
      this.toggleEventSubscription((byte)28);
      this.toggleEventSubscription((byte)40);
      this.toggleEventSubscription((byte)20);
      this.toggleEventSubscription((byte)21);
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)18, (byte)1);
      this.toggleEventSubscription((byte)26, (byte)1);
      this.toggleEventSubscription((byte)41);
      this.toggleEventSubscription((byte)25);
   }

   public void reloadCustomModes() {
      this.modesByName.clear();
      this.modesByName.putAll(this.builtinModes);
      File[] files = new File(this.customModesDir).listFiles();
      if (files != null) {
         for (File file2 : files) {
            this.loadCustomModeFile(file2);
         }
      }

      this.syncModeSettingOptions();
   }

   private void loadCustomModeFile(File file) {
      if (file.getName().endsWith(".json")) {
         MotionModifierSpeedMode motionModifierSpeedMode = this.parseCustomModeFile(file);
         if (motionModifierSpeedMode == null) {
            return;
         }

         this.modesByName.put(motionModifierSpeedMode.getName(), motionModifierSpeedMode);
      }
   }

   private MotionModifierSpeedMode parseCustomModeFile(File file) {
      String name2 = file.getName();
      String str = name2.substring(0, Math.max(name2.length() - 5, 0));
      MotionModifierSpeedMode motionModifierSpeedMode = new MotionModifierSpeedMode(str, this);
      JsonObject json = ClientFileUtil.readJsonObject(this.customModesDir, name2, (Runnable)null);
      if (json == null) {
         return null;
      } else {
         FeatureListJsonCodec featureListJsonCodec = JSON_CODEC;
         featureListJsonCodec.setFeatures2(new Module[]{motionModifierSpeedMode.dummy});
         featureListJsonCodec = JSON_CODEC;
         if (!featureListJsonCodec.deserializeFromObject(json, true, obj2 -> true)) {
            System.out.println("Failed to read speed");
            return null;
         } else {
            return motionModifierSpeedMode;
         }
      }
   }

   @Override
   public void onPacketDelay(EventPacketDelay event) {
      if (!this.isSuppressed()) {
         this.getActiveMode().onOutgoingPacketDelay(event);
      }
   }

   @Override
   public void onMotion(EventMotion event) {
      this.setSuffix(this.mode.getSelectedValue());
      if (!this.isSuppressed()) {
         this.getActiveMode().onMotion(event);
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
      if (!this.isSuppressed()) {
         this.getActiveMode().onMoveEntity(event);
      }
   }

   @Override
   public void onUpdate2() {
      if (!this.isSuppressed()) {
         this.getActiveMode().onPreUpdate();
      }
   }

   @Override
   public void onMoveInput3(EventMoveInput event) {
      if (!this.isSuppressed()) {
         this.getActiveMode().onPreMoveInput(event);
      }
   }

   @Override
   public void onMoveInput(EventMoveInput event) {
      if (!this.isSuppressed()) {
         this.getActiveMode().onPostMoveInput(event);
      }
   }

   @Override
   public void onMove(EventMove event) {
      if (!this.isSuppressed()) {
         this.getActiveMode().onMoveFlying(event);
         if (mc.thePlayer.fallDistance > 4.0F && !this.mode.getSelectedValue().equals("LegitHop")) {
            event.cancel();
         }

         if (!BlockUtil.isScaffoldActiveAndValid() && !this.correctMovement.getValue()) {
            event.setYaw(MoveUtil.getMovementYaw());
         }
      }
   }

   @Override
   public void onMove2(EventMove event) {
      if (!this.isSuppressed()) {
         if (!BlockUtil.isScaffoldActiveAndValid() && !this.correctMovement.getValue()) {
            event.setYaw(MoveUtil.getMovementYaw());
         }

         this.getActiveMode().onJumpMove(event);
      }
   }

   @Override
   public void onTick() {
      this.updateSuppressionState();
      if (!this.isSuppressed()) {
         this.getActiveMode().onEarlyTick();
      }
   }

   @Override
   public void onPacket2(EventPacket event) {
      if (!this.isSuppressed()) {
         this.getActiveMode().onSendPacket(event);
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (!this.isSuppressed()) {
         this.getActiveMode().onReadPacket(event);
      }
   }

   @Override
   public void onTimer2(EventTimer event) {
      if (!this.isSuppressed()) {
         this.getActiveMode().onTimer(event);
      }
   }

   @Override
   public void onTimer(EventTimer event) {
      if (!this.isSuppressed()) {
         this.getActiveMode().onTimer(event);
      }
   }

   @Override
   public void onUpdate() {
      if (!this.isSuppressed()) {
         this.getActiveMode().onPostUpdate();
      }
   }

   @Override
   public void onAIMoveSpeed(EventAIMoveSpeed event) {
      if (!this.isSuppressed()) {
         this.getActiveMode().onAIMoveSpeed(event);
      }
   }

   private void registerMode(SpeedMode speedMode) {
      this.modesByName.put(speedMode.getName(), speedMode);
   }

   private SpeedMode getActiveMode() {
      return (SpeedMode)(this.modesByName.getOrDefault(this.mode.getSelectedValue(), this.vOnGroundSpeedMode));
   }

   private void updateSuppressionState() {
      this.suppressedByEnvironment.set(mc.thePlayer != null && (mc.thePlayer.isInWater() && this.notWhileInWater.getValue() || mc.thePlayer.isInWeb() && this.notWhileInCobweb.getValue()));
   }

   private boolean isSuppressed() {
      return this.suppressedByEnvironment.get();
   }

   private void syncModeSettingOptions() {
      if (!this.modesByName.containsKey(this.mode.getSelectedValue())) {
         this.mode.setSelectedValue((String)this.modesByName.keySet().iterator().next());
      }

      StringValue mode3 = this.mode;
      String[] strings = ((Map<String, ?>)this.modesByName).keySet().stream().sorted(Comparator.comparing(String::toLowerCase)).toArray(String[]::new);
      mode3.setOptions(strings);
   }

   private void onCustomModeCreated(Path path) {
      this.loadCustomModeFile(path.toFile());
      this.syncModeSettingOptions();
   }

   private boolean isAdditionalSpeedVisible() {
      return this.mode.getSelectedValue().equals("EntitySpeed");
   }

   private boolean isAllDirectionSprintVisible() {
      return this.mode.getSelectedValue().equals("45Degree");
   }

   private boolean isAutoJumpVisible() {
      return this.mode.getSelectedValue().equals("45Degree");
   }

   private boolean isMouseSensiVisible() {
      return this.mode.getSelectedValue().equals("45Degree");
   }

   private boolean isInteractSpeedVisible() {
      return this.mode.getSelectedValue().equals("Interact");
   }

   private boolean isTimeManipulationTpTicksVisible() {
      return this.mode.getSelectedValue().equals("TimeManipulation");
   }

   private boolean isStrafeVisible() {
      return this.mode.getSelectedValue().equals("VOnGround") || this.mode.getSelectedValue().equals("VBhop");
   }

   private boolean isDamageSpeedVisible() {
      return this.mode.getSelectedValue().equals("Verus") && this.damageBoost.getValue();
   }

   private boolean isDamageBoostVisible() {
      return this.mode.getSelectedValue().equals("Verus");
   }

   private boolean isDojoSpeedVisible() {
      return this.mode.getSelectedValue().equals("Dojo");
   }

   private boolean isVanillaSpeedVisible() {
      return this.mode.getSelectedValue().equals("VOnGround") || this.mode.getSelectedValue().equals("VBhop");
   }

   private boolean isMatrixSpeedsVisible() {
      return this.mode.getSelectedValue().equals("MatrixSpeeds");
   }

   private boolean isMatrixSpeedVisible() {
      return this.mode.getSelectedValue().equals("MatrixSpeeds");
   }

   private boolean isMatrixLowHopVisible() {
      return this.mode.getSelectedValue().equals("MatrixHop") || this.mode.getSelectedValue().equals("MatrixSlowHop");
   }

   private boolean isVerusSpeedsVisible() {
      return this.mode.getSelectedValue().equals("VerusSpeeds");
   }

   private boolean isVulcanSpeedVisible() {
      return this.mode.getSelectedValue().equals("Vulcan");
   }

   private boolean isVulcanGroundVisible() {
      return this.mode.getSelectedValue().equals("Vulcan") && this.vulcanMode.getSelectedValue().equals("OldGround");
   }





}
