package net.nekoaug.modules.movement;

import net.minecraft.network.play.client.C03PacketPlayer;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.DecimalFormat;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.ClickListener;
import net.nekoaug.events.listeners.RenderListener;
import net.nekoaug.utils.file.DirectoryWatchService;
import net.nekoaug.events.listeners.BlockBoundingBoxListener;
import net.nekoaug.events.EventMove;
import net.nekoaug.events.listeners.MotionListener;
import net.nekoaug.utils.file.ClientFileUtil;
import net.nekoaug.utils.file.DirectoryWatcher;
import net.nekoaug.events.listeners.SilentSlotListener;
import net.nekoaug.utils.file.ClientPaths;
import net.nekoaug.events.EventClick;
import net.nekoaug.settings.Setting;
import net.nekoaug.events.EventPacketDelay;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.events.listeners.MoveListener;
import net.nekoaug.events.EventBlockBoundingBox;
import net.nekoaug.events.listeners.PacketDelayListener;
import net.nekoaug.events.listeners.MoveEntityListener;
import net.nekoaug.utils.world.BlockUtil;
import net.nekoaug.events.listeners.MoveInputListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.render.RenderUtil;
import net.nekoaug.config.FeatureListJsonCodec;
import net.nekoaug.modules.modes.fly.Verus3FlyMode;
import net.nekoaug.modules.modes.fly.Verus1FlyMode;
import net.nekoaug.modules.modes.fly.Vanilla1FlyMode;
import net.nekoaug.modules.modes.fly.Verus2FlyMode;
import net.nekoaug.modules.modes.fly.VerusCombinedFlyMode;
import net.nekoaug.modules.modes.fly.UniversoCraftFlyMode;
import net.nekoaug.modules.modes.fly.MotionModifierFlyMode;
import net.nekoaug.modules.modes.fly.FlyMode;
import net.nekoaug.modules.modes.fly.AirJumpFlyMode;
import net.nekoaug.modules.modes.fly.CubeCraftFlyMode;
import net.nekoaug.modules.modes.fly.GrimFlyMode;
import net.nekoaug.modules.modes.fly.AirPlaceFlyMode;
import net.nekoaug.modules.modes.fly.Polar2FlyMode;
import net.nekoaug.modules.modes.fly.Minemora1FlyMode;
import net.nekoaug.modules.modes.fly.OldGommeFlyMode;
import net.nekoaug.modules.modes.fly.BedwarsPracticeFlyMode;
import net.nekoaug.modules.modes.fly.VulcanFlyMode;
import net.nekoaug.modules.modes.fly.GroundCollisionFlyMode;
import net.nekoaug.modules.modes.fly.Polar3FlyMode;
import net.nekoaug.modules.modes.fly.Vanilla2FlyMode;
import net.nekoaug.modules.modes.fly.IntaveBoatFlyMode;
import net.nekoaug.modules.modes.fly.OldVerusFlyMode;
import net.nekoaug.modules.modes.fly.PolarFlyMode;
import net.nekoaug.modules.modes.fly.Minemora2FlyMode;
import net.nekoaug.NekoAug;
import net.nekoaug.settings.SettingChangeListener;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.events.listeners.StepListener;
import net.nekoaug.events.EventStep;
import net.nekoaug.modules.modes.fly.SmoothVanillaFlyMode;
import net.nekoaug.modules.modes.fly.DefaultVanillaFlyMode;
import net.nekoaug.modules.modes.fly.CreativeFlyMode;
import net.nekoaug.modules.modes.fly.NcpFlyMode;
import net.nekoaug.modules.modes.fly.OldNcpFlyMode;
import net.nekoaug.modules.modes.fly.BlockDropFlyMode;
import net.nekoaug.modules.modes.fly.Aac1910FlyMode;
import net.nekoaug.modules.modes.fly.Aac305FlyMode;
import net.nekoaug.modules.modes.fly.Aac316FlyMode;
import net.nekoaug.modules.modes.fly.Aac3312FlyMode;
import net.nekoaug.modules.modes.fly.Aac3312GlideFlyMode;
import net.nekoaug.modules.modes.fly.Aac3313FlyMode;
import net.nekoaug.modules.modes.fly.HypixelFlyMode;
import net.nekoaug.modules.modes.fly.BoostHypixelFlyMode;
import net.nekoaug.modules.modes.fly.FreeHypixelFlyMode;
import net.nekoaug.modules.modes.fly.NeruxVaceFlyMode;
import net.nekoaug.modules.modes.fly.MinesuchtFlyMode;
import net.nekoaug.modules.modes.fly.BlocksMcFlyMode;
import net.nekoaug.modules.modes.fly.BlocksMc2FlyMode;
import net.nekoaug.modules.modes.fly.SpartanFlyMode;
import net.nekoaug.modules.modes.fly.Spartan2FlyMode;
import net.nekoaug.modules.modes.fly.BugSpartanFlyMode;
import net.nekoaug.modules.modes.fly.VulcanOldFlyMode;
import net.nekoaug.modules.modes.fly.VulcanGhostFlyMode;
import net.nekoaug.modules.modes.fly.VerusDamageFlyMode;
import net.nekoaug.modules.modes.fly.VerusGlideFlyMode;
import net.nekoaug.modules.modes.fly.SentinelFlyMode;
import net.nekoaug.modules.modes.fly.MineSecureFlyMode;
import net.nekoaug.modules.modes.fly.HawkEyeFlyMode;
import net.nekoaug.modules.modes.fly.HacFlyMode;
import net.nekoaug.modules.modes.fly.WatchCatFlyMode;
import net.nekoaug.modules.modes.fly.JetpackFlyMode;
import net.nekoaug.modules.modes.fly.KeepAliveFlyMode;
import net.nekoaug.modules.modes.fly.CollideFlyMode;
import net.nekoaug.modules.modes.fly.JumpFlyMode;
import net.nekoaug.modules.modes.fly.FlagFlyMode;
import net.nekoaug.modules.modes.fly.FireballFlyMode;
import net.nekoaug.modules.modes.fly.ClipFlyMode;
import net.nekoaug.modules.modes.fly.FakeGroundFlyMode;
import net.nekoaug.modules.modes.fly.FunCraftFlyMode;
import net.nekoaug.modules.modes.fly.TeleportRewinsideFlyMode;
import net.nekoaug.utils.UnaryFunction;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.events.EventMotion;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.StringValue;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.utils.TimeHelper;
import net.minecraft.block.Block;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.network.PacketThreadUtil;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.util.Vec3;

public class Fly
   extends Module
   implements ClickListener,
   SilentSlotListener,
   MoveListener,
   BlockBoundingBoxListener,
   MoveEntityListener,
   MoveInputListener,
   UpdateListener,
   MotionListener,
   RenderListener,
   PacketListener,
   PacketDelayListener,
   StepListener,
   TickListener {
   private EntityDragon enderDragon2;
   public final StringValue mode;
   public final BooleanValue waitForDamage;
   public final BooleanValue autoJump;
   public final BooleanValue onGroundPacket;
   public final DoubleValue vanillaSpeed;
   public final DoubleValue vanillaSpeedHorizontal;
   public final DoubleValue vanillaSpeedVertical;
   public final DoubleValue verusSpeed;
   public final BooleanValue onlyOnGround;
   public final DoubleValue verusSpeedCombined;
   public final DoubleValue cubeCraftSpeed;
   public final DoubleValue cubeCraftStopDuration;
   public final DoubleValue collisionY;
   public final DoubleValue height;
   public final DoubleValue boost;
   public final BooleanValue onWater;
   public final BooleanValue onWeb;
   public final BooleanValue helpMessage;
   public final DoubleValue vulcanCollisionY;
   public final BooleanValue timer;
   public final DoubleValue timerSpeed;
   public final DoubleValue timerSpeedEnd;
   public final BooleanValue disableAura;
   public final BooleanValue cancelS08;
   public final StringValue blinkMode;
   public final BooleanValue vanillaKickBypass;
   public final DoubleValue ncpMotion;
   public final BooleanValue defaultSmooth;
   public final DoubleValue defaultSpeed;
   public final DoubleValue defaultVertical;
   public final BooleanValue defaultKickBypass;
   public final StringValue defaultKickBypassMode;
   public final DoubleValue defaultKickBypassMotion;
   public final BooleanValue defaultNoClip;
   public final BooleanValue defaultSpoofGround;
   public final DoubleValue aacSpeed;
   public final BooleanValue aacFast;
   public final DoubleValue aacMotion;
   public final DoubleValue aacMotion2;
   public final BooleanValue hypixelBoost;
   public final DoubleValue hypixelBoostDelay;
   public final DoubleValue hypixelBoostTimer;
   public final DoubleValue neruxVaceTicks;
   public final BooleanValue verusDamage;
   public final StringValue verusDamageBoostMode;
   public final BooleanValue verusDamageReDamage;
   public final BooleanValue blocksMcStable;
   public final BooleanValue blocksMcTimerSlowed;
   public final DoubleValue blocksMcBoostSpeed;
   public final DoubleValue blocksMcExtraSpeed;
   public final BooleanValue blocksMcStopOnLanding;
   public final BooleanValue blocksMcStopOnNoMove;
   public final BooleanValue blocksMcDebug;
   public final StringValue fireballPitchMode;
   public final DoubleValue fireballPitch;
   public final BooleanValue fireballInvertYaw;
   public final StringValue fireballAuto;
   public final BooleanValue fireballSwing;
   public final DoubleValue fireballTry;
   public final StringValue fireballThrowMode;
   public final DoubleValue fireballEdgeThreshold;
   public final DoubleValue blockDropHorizontalSpeed;
   public final DoubleValue blockDropVerticalSpeed;
   public final DoubleValue clipX;
   public final DoubleValue clipY;
   public final DoubleValue clipZ;
   public final DoubleValue clipDelay;
   public final DoubleValue clipMotionX;
   public final DoubleValue clipMotionY;
   public final DoubleValue clipMotionZ;
   public final BooleanValue clipSpoofGround;
   public final BooleanValue clipGroundWhenClip;
   public final DoubleValue clipTimer;
   public final BooleanValue fakeGroundNoJump;
   public final BooleanValue fakeGroundJumpUpY;
   public final DoubleValue funCraftTimer;
   public volatile boolean wasFired;
   public volatile boolean hasFirePos;
   public volatile double firePosX;
   public volatile double firePosY;
   public volatile double firePosZ;
   private final BooleanValue distanceFlown;
   private final BooleanValue spigotFlyKickBypass;
   private final BooleanValue disableAtSetback;
   private final BooleanValue enderDragon;
   private final BooleanValue enderDragonSound;
   private final DecimalFormat distanceFormat;
   private Vec3 lastPosition;
   private double distanceFlown2;
   private long flyStartTimeMs;
   private final TimeHelper timeHelper;
   private final TimeHelper kickBypassTimer = new TimeHelper();
   private final HashMap modesByName;
   private final ConcurrentHashMap customModeHashes;
   private final HashMap builtinModes;
   private final AirJumpFlyMode airJumpFlyMode;
   private final String customModesDir;
   private static final FeatureListJsonCodec JSON_CODEC = new FeatureListJsonCodec();
   private static Setting[] cachedSettings;

   public Fly() {
       super("Fly", "Fliegen", new Color(123, 240, 156), Categorys.MOVEMENT);
      this.enderDragon2 = null;
      this.mode = new StringValue(this, "Mode", "", new String[0]);
      this.waitForDamage = (BooleanValue)new BooleanValue(this, "WaitForDamage", true).withVisibility(() -> this.isWaitForDamageVisible());
      this.autoJump = (BooleanValue)new BooleanValue(this, "AutoJump", true).withVisibility(() -> this.isAutoJumpVisible());
      this.onGroundPacket = (BooleanValue)new BooleanValue(this, "OnGroundPacket", true).withVisibility(() -> this.isOnGroundPacketVisible());
      this.vanillaSpeed = new DoubleValue(this, "VanillaSpeed", 1.0, 0.1, 9.0, 1).visibleWhen(() -> this.isVanillaSpeedVisible());
      this.vanillaSpeedHorizontal = new DoubleValue(this, "VanillaSpeedHorizontal", 1.0, 0.1, 9.0, 1).visibleWhen(() -> this.isVanillaSpeedHorizontalVisible());
      this.vanillaSpeedVertical = new DoubleValue(this, "VanillaSpeedVertical", 0.4, 0.1, 9.0, 1).visibleWhen(() -> this.isVanillaSpeedVerticalVisible());
      this.verusSpeed = new DoubleValue(this, "VerusSpeed", 1.0, 0.1, 9.0, 1).visibleWhen(() -> this.isVerusSpeedVisible());
      this.onlyOnGround = (BooleanValue)new BooleanValue(this, "OnlyOnGround", true).withVisibility(() -> this.isOnlyOnGroundVisible());
      this.verusSpeedCombined = new DoubleValue(this, "VerusSpeedCombined", 1.0, 0.1, 9.0, 1).named("VerusSpeed").visibleWhen(() -> this.isVerusSpeedCombinedVisible());
      this.cubeCraftSpeed = new DoubleValue(this, "CubeCraftSpeed", 3.0, 0.0, 5.0, 2).visibleWhen(() -> this.isCubeCraftSpeedVisible());
      this.cubeCraftStopDuration = new DoubleValue(this, "CubeCraftStopDuration", 4.0, 0.0, 5.0, 1).visibleWhen(() -> this.isCubeCraftStopDurationVisible());
      this.collisionY = new DoubleValue(this, "CollisionY", 1.0, 0.0, 1.0, 2).visibleWhen(() -> this.isCollisionYVisible());
      DoubleValue stringValue10 = new DoubleValue(this, "Height", 1.0, 1.0, 8.0, 2);
      SettingVisibilityCondition condition13 = () -> {
         return this.mode.getSelectedValue().equals("OldGomme");
      };
      this.height = stringValue10.visibleWhen(condition13);
      DoubleValue stringValue11 = new DoubleValue(this, "Boost", 1.0, 1.0, 8.0, 2);
      this.boost = stringValue11.visibleWhen(() -> this.isBoostVisible());
      this.onWater = (BooleanValue)new BooleanValue(this, "OnWater", true).withVisibility(() -> this.isOnWaterVisible());
      this.onWeb = (BooleanValue)new BooleanValue(this, "OnWeb", true).withVisibility(() -> this.isOnWebVisible());
      this.helpMessage = (BooleanValue)new BooleanValue(this, "HelpMessage", true).withVisibility(() -> this.isHelpMessageVisible());
      stringValue11 = new DoubleValue(this, "VulcanCollisionY", 1.0, 0.0, 1.0, 2);
      stringValue11 = stringValue11.named("CollisionY");
      this.vulcanCollisionY = stringValue11.visibleWhen(() -> this.isVulcanCollisionYVisible());
      this.timer = (BooleanValue)new BooleanValue(this, "Timer", true).withVisibility(() -> this.isTimerVisible());
      stringValue11 = new DoubleValue(this, "TimerSpeed", 5.0, 0.2, 10.0, 2);
      SettingVisibilityCondition condition20 = () -> {
         return this.mode.getSelectedValue().equals("Vulcan") && this.timer.getValue();
      };
      this.timerSpeed = stringValue11.visibleWhen(condition20);
      stringValue11 = new DoubleValue(this, "TimerSpeedEnd", 1.0, 0.2, 50.0, 2);
      this.timerSpeedEnd = stringValue11.visibleWhen(() -> this.isTimerSpeedEndVisible());
      this.disableAura = new BooleanValue(this, "DisableAura", false);
      this.cancelS08 = new BooleanValue(this, "CancelS08", false);
      this.blinkMode = new StringValue(this, "BlinkMode", "None", new String[]{"None", "OnlyIncoming", "OnlyOutgoing", "Both"});
      this.vanillaKickBypass = (BooleanValue)new BooleanValue(this, "VanillaKickBypass", false).withVisibility(() -> this.isFlyMode("SmoothVanilla", "DefaultVanilla"));
      this.ncpMotion = new DoubleValue(this, "NCPMotion", 0.0, 0.0, 1.0, 2).visibleWhen(() -> this.isFlyMode("NCP"));
      this.defaultSmooth = (BooleanValue)new BooleanValue(this, "Smooth", false).withVisibility(() -> this.isFlyMode("DefaultVanilla"));
      this.defaultSpeed = new DoubleValue(this, "Speed", 2.0, 0.0, 5.0, 2).visibleWhen(() -> this.isFlyMode("DefaultVanilla"));
      this.defaultVertical = new DoubleValue(this, "Vertical", 2.0, 0.0, 5.0, 2).visibleWhen(() -> this.isFlyMode("DefaultVanilla"));
      this.defaultKickBypass = (BooleanValue)new BooleanValue(this, "KickBypass", false).withVisibility(() -> this.isFlyMode("DefaultVanilla"));
      this.defaultKickBypassMode = (StringValue)new StringValue(this, "KickBypassMode", "Packet", new String[]{"Motion", "Packet"}).withVisibility(() -> this.isFlyMode("DefaultVanilla"));
      this.defaultKickBypassMotion = new DoubleValue(this, "KickBypass-MotionSpeed", 0.0626, 0.0, 1.0, 4).visibleWhen(() -> this.isFlyMode("DefaultVanilla"));
      this.defaultNoClip = (BooleanValue)new BooleanValue(this, "NoClip", false).withVisibility(() -> this.isFlyMode("DefaultVanilla"));
      this.defaultSpoofGround = (BooleanValue)new BooleanValue(this, "SpoofGround", false).withVisibility(() -> this.isFlyMode("DefaultVanilla"));
      this.aacSpeed = new DoubleValue(this, "AAC1.9.10-Speed", 0.3, 0.0, 1.0, 2).visibleWhen(() -> this.isFlyMode("AAC1.9.10"));
      this.aacFast = (BooleanValue)new BooleanValue(this, "AAC3.0.5-Fast", true).withVisibility(() -> this.isFlyMode("AAC3.0.5"));
      this.aacMotion = new DoubleValue(this, "AAC3.3.12-Motion", 10.0, 0.0, 20.0, 2).visibleWhen(() -> this.isFlyMode("AAC3.3.12"));
      this.aacMotion2 = new DoubleValue(this, "AAC3.3.13-Motion", 10.0, 0.0, 20.0, 2).visibleWhen(() -> this.isFlyMode("AAC3.3.13"));
      this.hypixelBoost = (BooleanValue)new BooleanValue(this, "Hypixel-Boost", true).withVisibility(() -> this.isFlyMode("Hypixel"));
      this.hypixelBoostDelay = new DoubleValue(this, "Hypixel-BoostDelay", 1200.0, 0.0, 5000.0, 0).visibleWhen(() -> this.isFlyMode("Hypixel"));
      this.hypixelBoostTimer = new DoubleValue(this, "Hypixel-BoostTimer", 1.0, 0.0, 5.0, 2).visibleWhen(() -> this.isFlyMode("Hypixel"));
      this.neruxVaceTicks = new DoubleValue(this, "NeruxVace-Ticks", 6.0, 1.0, 40.0, 0).visibleWhen(() -> this.isFlyMode("NeruxVace"));
      this.verusDamage = (BooleanValue)new BooleanValue(this, "Damage", false).withVisibility(() -> this.isFlyMode("VerusDamage"));
      this.verusDamageBoostMode = (StringValue)new StringValue(this, "VerusDamageBoostMode", "Boost1", new String[]{"Boost1", "Boost2", "Boost3"}).withVisibility(() -> this.isFlyMode("VerusDamage"));
      this.verusDamageReDamage = (BooleanValue)new BooleanValue(this, "VerusDamageBoost3-ReDamage", true).withVisibility(() -> this.isFlyMode("VerusDamage"));
      this.blocksMcStable = (BooleanValue)new BooleanValue(this, "Stable", false).withVisibility(() -> this.isFlyMode("BlocksMC", "BlocksMC2"));
      this.blocksMcTimerSlowed = (BooleanValue)new BooleanValue(this, "TimerSlowed", true).withVisibility(() -> this.isFlyMode("BlocksMC", "BlocksMC2"));
      this.blocksMcBoostSpeed = new DoubleValue(this, "BoostSpeed", 6.0, 0.0, 20.0, 1).visibleWhen(() -> this.isFlyMode("BlocksMC", "BlocksMC2"));
      this.blocksMcExtraSpeed = new DoubleValue(this, "ExtraSpeed", 1.0, 0.0, 10.0, 1).visibleWhen(() -> this.isFlyMode("BlocksMC", "BlocksMC2"));
      this.blocksMcStopOnLanding = (BooleanValue)new BooleanValue(this, "StopOnLanding", true).withVisibility(() -> this.isFlyMode("BlocksMC", "BlocksMC2"));
      this.blocksMcStopOnNoMove = (BooleanValue)new BooleanValue(this, "StopOnNoMove", false).withVisibility(() -> this.isFlyMode("BlocksMC", "BlocksMC2"));
      this.blocksMcDebug = (BooleanValue)new BooleanValue(this, "Debug", false).withVisibility(() -> this.isFlyMode("BlocksMC", "BlocksMC2"));
      this.fireballPitchMode = (StringValue)new StringValue(this, "PitchMode", "Custom", new String[]{"Custom", "Smart"}).withVisibility(() -> this.isFlyMode("Fireball"));
      this.fireballPitch = new DoubleValue(this, "Pitch", 90.0, -90.0, 90.0, 2).visibleWhen(() -> this.isFlyMode("Fireball"));
      this.fireballInvertYaw = (BooleanValue)new BooleanValue(this, "InvertYaw", true).withVisibility(() -> this.isFlyMode("Fireball"));
      this.fireballAuto = (StringValue)new StringValue(this, "AutoFireball", "Spoof", new String[]{"Off", "Pick", "Spoof"}).withVisibility(() -> this.isFlyMode("Fireball"));
      this.fireballSwing = (BooleanValue)new BooleanValue(this, "Swing", true).withVisibility(() -> this.isFlyMode("Fireball"));
      this.fireballTry = new DoubleValue(this, "MaxFireballTry", 1.0, 1.0, 5.0, 0).visibleWhen(() -> this.isFlyMode("Fireball"));
      this.fireballThrowMode = (StringValue)new StringValue(this, "FireballThrow", "Normal", new String[]{"Normal", "Edge"}).withVisibility(() -> this.isFlyMode("Fireball"));
      this.fireballEdgeThreshold = new DoubleValue(this, "EdgeThreshold", 1.05, 0.0, 2.0, 2).visibleWhen(() -> this.isFlyMode("Fireball"));
      this.blockDropHorizontalSpeed = new DoubleValue(this, "BlockDrop-HorizontalSpeed", 1.0, 0.0, 5.0, 2).visibleWhen(() -> this.isFlyMode("BlockDrop"));
      this.blockDropVerticalSpeed = new DoubleValue(this, "BlockDrop-VerticalSpeed", 1.0, 0.0, 5.0, 2).visibleWhen(() -> this.isFlyMode("BlockDrop"));
      this.clipX = new DoubleValue(this, "ClipX", 2.0, 0.0, 20.0, 2).visibleWhen(() -> this.isFlyMode("Clip"));
      this.clipY = new DoubleValue(this, "ClipY", 2.0, 0.0, 20.0, 2).visibleWhen(() -> this.isFlyMode("Clip"));
      this.clipZ = new DoubleValue(this, "ClipZ", 2.0, 0.0, 20.0, 2).visibleWhen(() -> this.isFlyMode("Clip"));
      this.clipDelay = new DoubleValue(this, "ClipDelay", 500.0, 0.0, 5000.0, 0).visibleWhen(() -> this.isFlyMode("Clip"));
      this.clipMotionX = new DoubleValue(this, "ClipMotionX", 0.0, -5.0, 5.0, 2).visibleWhen(() -> this.isFlyMode("Clip"));
      this.clipMotionY = new DoubleValue(this, "ClipMotionY", 0.0, -5.0, 5.0, 2).visibleWhen(() -> this.isFlyMode("Clip"));
      this.clipMotionZ = new DoubleValue(this, "ClipMotionZ", 0.0, -5.0, 5.0, 2).visibleWhen(() -> this.isFlyMode("Clip"));
      this.clipSpoofGround = (BooleanValue)new BooleanValue(this, "ClipSpoofGround", false).withVisibility(() -> this.isFlyMode("Clip"));
      this.clipGroundWhenClip = (BooleanValue)new BooleanValue(this, "ClipGroundWhenClip", true).withVisibility(() -> this.isFlyMode("Clip"));
      this.clipTimer = new DoubleValue(this, "ClipTimer", 0.7, 0.05, 5.0, 2).visibleWhen(() -> this.isFlyMode("Clip"));
      this.fakeGroundNoJump = (BooleanValue)new BooleanValue(this, "FakeGround-NoJump", false).withVisibility(() -> this.isFlyMode("FakeGround"));
      this.fakeGroundJumpUpY = (BooleanValue)new BooleanValue(this, "FakeGround-JumpUpY", false).withVisibility(() -> this.isFlyMode("FakeGround"));
      this.funCraftTimer = new DoubleValue(this, "FunCraft-Timer", 1.0, 0.1, 10.0, 2).visibleWhen(() -> this.isFlyMode("FunCraft"));
      this.distanceFlown = new BooleanValue(this, "DistanceFlown", false);
      this.spigotFlyKickBypass = new BooleanValue(this, "SpigotFlyKickBypass", false);
      this.disableAtSetback = new BooleanValue(this, "DisableAtSetback", false);
      this.enderDragon = (BooleanValue)new BooleanValue(this, "EnderDragon", false).withChangeListener(() -> this.despawnEnderDragon());
      BooleanValue booleanValue10 = new BooleanValue(this, "EnderDragonSound", false);
      BooleanValue enderDragon3 = this.enderDragon;
      this.enderDragon.getClass();
      this.enderDragonSound = (BooleanValue)booleanValue10.withVisibility(() -> enderDragon3.getValue());
      this.distanceFormat = new DecimalFormat("0.0");
      this.lastPosition = new Vec3(0.0, 0.0, 0.0);
      this.flyStartTimeMs = 0L;
      this.timeHelper = new TimeHelper();
      this.modesByName = new HashMap();
      this.customModeHashes = new ConcurrentHashMap();
      this.customModesDir = ClientPaths.CLIENT_DIR + File.separator + "motionmodifier" + File.separator + "fly";
      ClientFileUtil.ensureDirectory(this.customModesDir);
      this.airJumpFlyMode = new AirJumpFlyMode("AirJump", this);
      this.registerMode(this.airJumpFlyMode);
      this.registerMode(new Vanilla1FlyMode("Vanilla1", this));
      this.registerMode(new Vanilla2FlyMode("Vanilla2", this));
      this.registerMode(new GroundCollisionFlyMode("GroundCollision", this));
      this.registerMode(new Minemora1FlyMode("Minemora1", this));
      this.registerMode(new Minemora2FlyMode("Minemora2", this));
      this.registerMode(new OldVerusFlyMode("OldVerus", this));
      this.registerMode(new Verus1FlyMode("Verus1", this));
      this.registerMode(new Verus2FlyMode("Verus2", this));
      this.registerMode(new Verus3FlyMode("Verus3", this));
      this.registerMode(new VerusCombinedFlyMode("VerusCombined", this));
      this.registerMode(new UniversoCraftFlyMode("UniversoCraft", this));
      this.registerMode(new CubeCraftFlyMode("CubeCraft", this));
      this.registerMode(new OldGommeFlyMode("OldGomme", this));
      this.registerMode(new GrimFlyMode("GrimFly", this));
      this.registerMode(new VulcanFlyMode("Vulcan", this));
      this.registerMode(new IntaveBoatFlyMode("IntaveBoat", this));
      this.registerMode(new BedwarsPracticeFlyMode("BedwarsPractice", this));
      this.registerMode(new AirPlaceFlyMode("AirPlace", this));
      this.registerMode(new PolarFlyMode("PolarFly", this));
      this.registerMode(new Polar2FlyMode("PolarFly2", this));
      this.registerMode(new Polar3FlyMode("PolarFly3", this));
      this.registerMode(new SmoothVanillaFlyMode("SmoothVanilla", this));
      this.registerMode(new DefaultVanillaFlyMode("DefaultVanilla", this));
      this.registerMode(new CreativeFlyMode("Creative", this));
      this.registerMode(new NcpFlyMode("NCP", this));
      this.registerMode(new OldNcpFlyMode("OldNCP", this));
      this.registerMode(new BlockDropFlyMode("BlockDrop", this));
      this.registerMode(new Aac1910FlyMode("AAC1.9.10", this));
      this.registerMode(new Aac305FlyMode("AAC3.0.5", this));
      this.registerMode(new Aac316FlyMode("AAC3.1.6-Gomme", this));
      this.registerMode(new Aac3312FlyMode("AAC3.3.12", this));
      this.registerMode(new Aac3312GlideFlyMode("AAC3.3.12-Glide", this));
      this.registerMode(new Aac3313FlyMode("AAC3.3.13", this));
      this.registerMode(new HypixelFlyMode("Hypixel", this));
      this.registerMode(new BoostHypixelFlyMode("BoostHypixel", this));
      this.registerMode(new FreeHypixelFlyMode("FreeHypixel", this));
      this.registerMode(new NeruxVaceFlyMode("NeruxVace", this));
      this.registerMode(new MinesuchtFlyMode("Minesucht", this));
      this.registerMode(new BlocksMcFlyMode("BlocksMC", this));
      this.registerMode(new BlocksMc2FlyMode("BlocksMC2", this));
      this.registerMode(new SpartanFlyMode("Spartan", this));
      this.registerMode(new Spartan2FlyMode("Spartan2", this));
      this.registerMode(new BugSpartanFlyMode("BugSpartan", this));
      this.registerMode(new VulcanOldFlyMode("VulcanOld", this));
      this.registerMode(new VulcanGhostFlyMode("VulcanGhost", this));
      this.registerMode(new VerusDamageFlyMode("VerusDamage", this));
      this.registerMode(new VerusGlideFlyMode("VerusGlide", this));
      this.registerMode(new SentinelFlyMode("SentinelFly", this));
      this.registerMode(new MineSecureFlyMode("MineSecure", this));
      this.registerMode(new HawkEyeFlyMode("HawkEye", this));
      this.registerMode(new HacFlyMode("HAC", this));
      this.registerMode(new WatchCatFlyMode("WatchCat", this));
      this.registerMode(new JetpackFlyMode("Jetpack", this));
      this.registerMode(new KeepAliveFlyMode("KeepAlive", this));
      this.registerMode(new CollideFlyMode("Collide", this));
      this.registerMode(new JumpFlyMode("Jump", this));
      this.registerMode(new FlagFlyMode("Flag", this));
      this.registerMode(new FireballFlyMode("Fireball", this));
      this.registerMode(new ClipFlyMode("Clip", this));
      this.registerMode(new FakeGroundFlyMode("FakeGround", this));
      this.registerMode(new FunCraftFlyMode("FunCraft", this));
      this.registerMode(new TeleportRewinsideFlyMode("TeleportRewinside", this));
      NekoAug.getInstance().getClass();
      this.builtinModes = new HashMap(this.modesByName);
      this.reloadCustomModes();
      DirectoryWatcher directoryWatcher = DirectoryWatchService.watch(this.customModesDir);
      directoryWatcher = directoryWatcher.onCreate(obj -> this.onCustomModeCreated((Path)obj));
      directoryWatcher = directoryWatcher.onModify(obj2 -> this.onCustomModeModified((Path)obj2));
      Consumer consumer3 = obj3 -> {
         String name2 = ((Path)obj3).toFile().getName();
         short s = 14605;
         if (name2.endsWith(".json")) {
            String str3 = name2.substring(0, name2.length() - 5);
            this.modesByName.remove(str3);
            this.syncModeSettingOptions();
         }
      };
      directoryWatcher.onDelete(consumer3).register();
   }

   @Override
   public void onEnable() {
      this.timeHelper.reset();
      mc.getTimer().timerSpeed = 1.0F;
      if (mc.thePlayer != null) {
         mc.thePlayer.setSpeedInAir(0.02F);
         mc.thePlayer.setSpeedOnGround(0.1F);
         mc.thePlayer.stepHeight = 0.6F;
         this.lastPosition = new Vec3(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
      }

      if (mc.thePlayer != null) {
         FlyMode activeMode = this.getActiveMode();
         activeMode.startY = mc.thePlayer.posY;
         activeMode.jumpY = mc.thePlayer.posY;
         activeMode.onEnable();
      }

      this.distanceFlown2 = 0.0;
      this.flyStartTimeMs = System.currentTimeMillis();
      if (mc.theWorld != null && mc.thePlayer != null && this.enderDragon.getValue()) {
         this.enderDragon2 = new FlyDragonEntity(this, mc.theWorld);
         mc.theWorld.addEntityToWorld(-1337, this.enderDragon2);
         this.enderDragon2.setPositionAndRotation(mc.thePlayer.posX, mc.thePlayer.posY - 2.6, mc.thePlayer.posZ, mc.thePlayer.rotationYaw - 180.0F, mc.thePlayer.rotationPitch);
      }
   }

   @Override
   public void onDisable() {
      mc.getTimer().timerSpeed = 1.0F;
      if (mc.thePlayer != null) {
         mc.thePlayer.setSpeedInAir(0.02F);
         mc.thePlayer.setSpeedOnGround(0.1F);
         mc.thePlayer.stepHeight = 0.6F;
      }

      if (mc.thePlayer != null) {
         this.getActiveMode().onDisable();
      }

      mc.getTimer().timerSpeed = 1.0F;
      this.despawnEnderDragon();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)28);
      this.toggleEventSubscription((byte)3);
      this.toggleEventSubscription((byte)20);
      this.toggleEventSubscription((byte)21);
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)18);
      this.toggleEventSubscription((byte)32);
      this.toggleEventSubscription((byte)26);
      this.toggleEventSubscription((byte)25);
      this.toggleEventSubscription((byte)40);
      this.toggleEventSubscription((byte)7);
      this.toggleEventSubscription((byte)34);
      this.toggleEventSubscription((byte)37);
   }

   @Override
   public void onStep() {
      this.getActiveMode().onPostStep();
   }

   @Override
   public void onStep(EventStep event) {
      this.getActiveMode().onStep(event);
   }

   @Override
   public void onTick2() {
      this.setSuffix(this.mode.getSelectedValue());
   }

   @Override
   public void onPacketDelay2(EventPacketDelay event) {
      if (mc.theWorld == null || mc.thePlayer == null || this.disableAtSetback.getValue() && event.getPacket() instanceof S08PacketPlayerPosLook) {
         PacketThreadUtil.runOnMainThreadImmediate(() -> {
            this.setToggled(false);
         });
      }

      if (this.blinkMode.getSelectedValue().equals("OnlyIncoming") || this.blinkMode.getSelectedValue().equals("Both")) {
         event.setDelayed(true);
      }

      this.getActiveMode().onIncomingPacketDelay(event);
   }

   @Override
   public void onPacketDelay(EventPacketDelay event) {
      if (this.blinkMode.getSelectedValue().equals("OnlyOutgoing") || this.blinkMode.getSelectedValue().equals("Both")) {
         event.setDelayed(true);
      }

      this.getActiveMode().onOutgoingPacketDelay(event);
   }

   private double absDiff(double d, double d2) {
      double d3;
      if (d >= d2) {
         d3 = d - d2;
      } else {
         d3 = d2 - d;
      }

      return d3;
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      this.getActiveMode().onBlockBoundingBox(event);
   }

   @Override
   public void onMotion(EventMotion event) {
      this.getActiveMode().onMotion(event);
      double posX = mc.thePlayer.posX;
      double d = this.absDiff(this.lastPosition.xCoord, posX);
      double posZ = mc.thePlayer.posZ;
      double d2 = this.absDiff(this.lastPosition.zCoord, posZ);
      this.distanceFlown2 = this.distanceFlown2 + Math.sqrt(d * d + d2 * d2);
      this.lastPosition = new Vec3(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
   }

   @Override
   public void onMotion() {
      this.getActiveMode().onPostMotion();
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
      this.getActiveMode().onMoveEntity(event);
   }

   @Override
   public void onUpdate2() {
      this.getActiveMode().onPreUpdate();
      this.getActiveMode().onUpdate();
      this.performSpigotKickBypass();
   }

   @Override
   public void onTick() {
      this.getActiveMode().onEarlyTick();
   }

   @Override
   public void onUpdate() {
      this.getActiveMode().onPostUpdate();
      if (this.enderDragon.getValue() && this.enderDragon2 != null) {
         this.enderDragon2.lastTickPosX = mc.thePlayer.lastTickPosX;
         this.enderDragon2.lastTickPosY = mc.thePlayer.lastTickPosY - 2.6;
         this.enderDragon2.lastTickPosZ = mc.thePlayer.lastTickPosZ;
         this.enderDragon2.setPosition(mc.thePlayer.posX, mc.thePlayer.posY - 2.6, mc.thePlayer.posZ);
         this.enderDragon2.setRotation(mc.thePlayer.rotationYaw - 180.0F, mc.thePlayer.rotationPitch);
      }
   }

   @Override
   public void onRender(float f, ScaledResolution sr) {
      if (this.distanceFlown.getValue()) {
         String str = "flown " + this.distanceFormat.format(this.distanceFlown2) + ";  Seconds: " + (System.currentTimeMillis() - this.flyStartTimeMs) / 1000L;
         mc.fontRendererObj.drawString(str, (int)((float)sr.getScaledWidth() / 2.0F - (float)mc.fontRendererObj.getStringWidth(str) / 2.0F), sr.getScaledHeight() - 65, -1);
      }

      RenderUtil.resetGlColorState();
   }

   @Override
   public void onMoveInput3(EventMoveInput event) {
      if (event.isJump()) {
         this.getActiveMode().onJump(event);
      }

      this.getActiveMode().onMoveInput(event);
   }

   @Override
   public void onMove(EventMove event) {
      this.getActiveMode().onMoveFlying(event);
      if (!BlockUtil.isScaffoldActiveAndValid()) {
         event.setYaw(MoveUtil.getMovementYaw());
      }
   }

   @Override
   public void onMove2(EventMove event) {
      if (!BlockUtil.isScaffoldActiveAndValid()) {
         event.setYaw(MoveUtil.getMovementYaw());
      }

      this.getActiveMode().onJumpMove(event);
   }

   @Override
   public void onPacket(EventPacket event) {
      if (this.cancelS08.getValue() && event.getPacket() instanceof S08PacketPlayerPosLook) {
         event.cancel();
      }

      this.getActiveMode().onReadPacket(event);
   }

   @Override
   public void onPacket2(EventPacket event) {
      this.getActiveMode().onSendPacket(event);
   }

   @Override
   public void onClick(EventClick event) {
      this.getActiveMode().onClick(event);
   }

   @Override
   public void onSilentSlot() {
      this.getActiveMode().onSilentSlot();
   }

   private FlyMode getActiveMode() {
      return (FlyMode)(this.modesByName.getOrDefault(this.mode.getSelectedValue(), this.airJumpFlyMode));
   }

   private void performSpigotKickBypass() {
      if (this.spigotFlyKickBypass.getValue()) {
         if (this.timeHelper.reached2(1000L) && mc.thePlayer != null && mc.theWorld != null) {
            double d = 0.0;

            for (int i = (int)mc.thePlayer.posY; i > 0; i--) {
               Block block = mc.theWorld.getBlockState(mc.thePlayer.posX, (double)i, mc.thePlayer.posZ).getBlock();
               if (block.isFullBlock()) {
                  d = (double)i + block.getBlockBoundsMaxY();
                  break;
               }
            }

            for (double j = mc.thePlayer.posY; j > d; j -= 8.0) {
               mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, j, mc.thePlayer.posZ, true));
            }

            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, d, mc.thePlayer.posZ, true));

            for (double k = d; k < mc.thePlayer.posY; k += 8.0) {
               mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, k, mc.thePlayer.posZ, true));
            }

            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, true));
            this.timeHelper.reset();
            return;
         }
      }
   }

   public void handleVanillaKickBypass() {
      if (this.vanillaKickBypass.getValue() && this.kickBypassTimer.reached2(1000L) && mc.thePlayer != null && mc.theWorld != null) {
         double d = 0.0;

         for (int i = (int)mc.thePlayer.posY; i > 0; i--) {
            Block block = mc.theWorld.getBlockState(mc.thePlayer.posX, (double)i, mc.thePlayer.posZ).getBlock();
            if (block.isFullBlock()) {
               d = (double)i + block.getBlockBoundsMaxY();
               break;
            }
         }

         for (double j = mc.thePlayer.posY; j > d; j -= 8.0) {
            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, j, mc.thePlayer.posZ, true));
         }

         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, d, mc.thePlayer.posZ, true));

         for (double k = d; k < mc.thePlayer.posY; k += 8.0) {
            mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, k, mc.thePlayer.posZ, true));
         }

         mc.thePlayer.sendQueue.addToSendQueueUnchecked(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, true));
         this.kickBypassTimer.reset();
      }
   }

   public void reloadCustomModes() {
      this.modesByName.clear();
      this.modesByName.putAll(this.builtinModes);
      this.customModeHashes.clear();
      File[] files = new File(this.customModesDir).listFiles();
      if (files != null) {
         for (File file2 : files) {
            this.loadCustomModeFile(file2);
         }
      }

      String[] strings = (String[])this.modesByName.keySet().stream().sorted().toArray(String[]::new);
      if (this.modesByName.get(this.mode.getSelectedValue()) == null) {
         String str = strings[0];
         this.mode.setSelectedValue(str);
      }

      this.mode.setOptions(strings);
   }

   private void loadCustomModeFile(File file) {
      if (file.getName().endsWith(".json")) {
         MotionModifierFlyMode motionModifierFlyMode = this.parseCustomModeFile(file, true);
         if (motionModifierFlyMode == null) {
            return;
         }

         this.modesByName.put(motionModifierFlyMode.getName(), motionModifierFlyMode);
      }
   }

   private MotionModifierFlyMode parseCustomModeFile(File file, boolean flag) {
      String str = file.getName().substring(0, Math.max(file.getName().length() - 5, 0));
      MotionModifierFlyMode motionModifierFlyMode = new MotionModifierFlyMode(str, this);
      JsonObject json = ClientFileUtil.readJsonObject(this.customModesDir, file.getName(), (Runnable)null);
      if (json == null) {
         return null;
      } else {
         JSON_CODEC.setFeatures2(new Module[]{motionModifierFlyMode.dummy});
         if (!JSON_CODEC.deserializeFromObject(json, true, obj2 -> true)) {
            System.out.println("Failed to read fly");
            return null;
         } else if (!flag) {
            return motionModifierFlyMode;
         } else {
            try {
               this.customModeHashes.put(str, MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file.toPath())));
               return motionModifierFlyMode;
            } catch (IOException | NoSuchAlgorithmException e) {
               throw new RuntimeException(e);
            }
         }
      }
   }

   private void despawnEnderDragon() {
      if (this.enderDragon2 != null && mc.theWorld != null && this.enderDragon.getValue()) {
         mc.theWorld.removeEntity(this.enderDragon2);
      }
   }

   private void registerMode(FlyMode flyMode) {
      this.modesByName.put(flyMode.getName(), flyMode);
   }

   private void syncModeSettingOptions() {
      if (!this.modesByName.containsKey(this.mode.getSelectedValue())) {
         this.mode.setSelectedValue((String)this.modesByName.keySet().iterator().next());
      }

      StringValue mode3 = this.mode;
      String[] strings = ((Map<String, ?>)this.modesByName).keySet().stream().sorted(Comparator.comparing(String::toLowerCase)).toArray(String[]::new);
      mode3.setOptions(strings);
   }

   private void onCustomModeModified(Path path) {
      this.loadCustomModeFile(path.toFile());
      this.syncModeSettingOptions();
   }

   private void onCustomModeCreated(Path path) {
      this.loadCustomModeFile(path.toFile());
      this.syncModeSettingOptions();
   }

   private boolean isTimerSpeedEndVisible() {
      return this.mode.getSelectedValue().equals("Vulcan") && this.timer.getValue();
   }

   private boolean isTimerVisible() {
      return this.mode.getSelectedValue().equals("Vulcan");
   }

   private boolean isVulcanCollisionYVisible() {
      return this.mode.getSelectedValue().equals("Vulcan");
   }

   private boolean isHelpMessageVisible() {
      return this.mode.getSelectedValue().equals("IntaveBoat");
   }

   private boolean isOnWebVisible() {
      return this.mode.getSelectedValue().equals("GroundCollision");
   }

   private boolean isOnWaterVisible() {
      return this.mode.getSelectedValue().equals("GroundCollision");
   }

   private boolean isBoostVisible() {
      return this.mode.getSelectedValue().equals("OldGomme");
   }

   private boolean isCollisionYVisible() {
      return this.mode.getSelectedValue().equals("GroundCollision");
   }

   private boolean isCubeCraftStopDurationVisible() {
      return this.mode.getSelectedValue().equals("CubeCraft");
   }

   private boolean isCubeCraftSpeedVisible() {
      return this.mode.getSelectedValue().equals("CubeCraft");
   }

   private boolean isVerusSpeedCombinedVisible() {
      return this.mode.getSelectedValue().equals("VerusCombined");
   }

   private boolean isOnlyOnGroundVisible() {
      return this.mode.getSelectedValue().equals("OldVerus");
   }

   private boolean isVerusSpeedVisible() {
      return this.mode.getSelectedValue().equals("OldVerus");
   }

   private boolean isFlyMode(String... modes) {
      String selected = this.mode.getSelectedValue();

      for (String m : modes) {
         if (m.equals(selected)) {
            return true;
         }
      }

      return false;
   }

   private boolean isVanillaSpeedVerticalVisible() {
      return this.isFlyMode("Vanilla2", "KeepAlive");
   }

   private boolean isVanillaSpeedHorizontalVisible() {
      return this.mode.getSelectedValue().equals("Vanilla2");
   }

   private boolean isVanillaSpeedVisible() {
      return this.isFlyMode("Vanilla1", "BugSpartan", "KeepAlive", "MineSecure");
   }

   private boolean isOnGroundPacketVisible() {
      return this.mode.getSelectedValue().equals("AirJump");
   }

   private boolean isAutoJumpVisible() {
      return this.isFlyMode("AirJump", "Fireball");
   }

   private boolean isWaitForDamageVisible() {
      return this.mode.getSelectedValue().equals("Vanilla1") || this.mode.getSelectedValue().equals("Vanilla2");
   }

   public static BooleanValue getEnderDragonSoundSetting(Fly fly) {
      return fly.enderDragonSound;
   }

   static {
      setCachedSettings((Setting[])null);
   }

   public static void setCachedSettings(Setting[] settings2) {
      cachedSettings = settings2;
   }

   public static Setting[] getCachedSettings() {
      return cachedSettings;
   }

}
