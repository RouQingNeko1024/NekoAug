package net.nekoaug.mmd;

import java.io.File;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.nekoaug.mmd.core.animation.AnimationController;
import net.nekoaug.mmd.core.animation.BoneAnimator;
import net.nekoaug.mmd.core.animation.VmdAnimation;
import net.nekoaug.mmd.core.io.PmxParser;
import net.nekoaug.mmd.core.io.VmdParser;
import net.nekoaug.mmd.core.model.PmxModel;


/**
 * MMD model + animation + physics pipeline.
 *
 * The heavy lifting lives in net.nekoaug.mmd.core (ported from the openmmd reference
 * implementation): PmxParser/VmdParser for files, AnimationController for keyframe
 * interpolation + IK, BoneAnimator for skin matrices, PhysicsWorld for rigid bodies.
 */
public final class MmdManager {
   private final java.util.Map<String, MmdPlayerContext> playerContexts = new java.util.concurrent.ConcurrentHashMap<String, MmdPlayerContext>();

   private net.nekoaug.modules.client.MmdPlayerModel settings() {
      try {
         if (net.nekoaug.ClientManagers.moduleManager == null) {
            return null;
         }
         return net.nekoaug.ClientManagers.moduleManager.mmdPlayerModel;
      } catch (Throwable throwable) {
         return null;
      }
   }

   public static final class MmdPlayerContext {
      public MmdAnimator animator;
      public String action = "";
      public boolean lastSwinging;
      public long lastUpdateNanos = System.nanoTime();
      public final float[] velocity = new float[3];
      public float speed;
   public double lastMeasuredX = Double.NaN;
   public double lastMeasuredY = Double.NaN;
   public double lastMeasuredZ = Double.NaN;
   public boolean hasMeasured;
   }

   public MmdPlayerContext contextFor(EntityPlayer player) {
      String key = player == null ? "null" : String.valueOf(player.getUniqueID());
      MmdPlayerContext context = (MmdPlayerContext)this.playerContexts.get(key);

      if (context == null) {
         context = new MmdPlayerContext();
         context.animator = new MmdAnimator(this.model);
         this.playerContexts.put(key, context);
      } else if (context.animator == null) {
         context.animator = new MmdAnimator(this.model);
      }

      return context;
   }

   public int getTrackedPlayerCount() {
      return this.playerContexts.size();
   }


   public static final MmdManager INSTANCE = new MmdManager();
   private PmxModel model;
   private AnimationController controller;
   private BoneAnimator animator;
   private static final boolean LEG_DEBUG = Boolean.getBoolean("nekoaug.debug.legs");
   private final java.util.Set<String> failedClasses = java.util.Collections.synchronizedSet(new java.util.HashSet<String>());
   private final java.util.Map<String, Integer> diagnosedClasses = java.util.Collections.synchronizedMap(new java.util.HashMap<String, Integer>());
   private static int legFrames;
   private MmdPhysicsLite physics;
   private MmdMorphApplier morphApplier;
   private MmdAnimator stateAnimator;
   private final MmdHandItem handItem = new MmdHandItem();
   private boolean lastSwinging;
   private long swingCount;
   private long lastDebugSwing;
   private MmdAnimationSet defaultAnimations;
   private String defaultAction = "";
   private double lastMeasuredX = Double.NaN;
   private double lastMeasuredY = Double.NaN;
   private double lastMeasuredZ = Double.NaN;
   private final float[] measuredVelocity = new float[3];
   private float measuredSpeed;
   private float currentBodyYaw;
   private File modelDir;
   private File lastModelFile;
   private File lastAnimationFile;
   private String status = "not loaded";
   private boolean loading = false;
   private long renderCalls = 0L;
   private long lastUpdateNanos = System.nanoTime();
   public float scale = 1.0F;
   public float offsetY = 0.0F;
   public float offsetX = 0.0F;
   public float offsetZ = 0.0F;
   public float speed = 1.0F;
   public boolean loop = true;
   public boolean physicsEnabled = true;
   public boolean animationEnabled = true;

   private MmdManager() {
   }

   public boolean isReady() {
      return this.model != null;
   }

   public String getStatus() {
      return this.status;
   }

   private final KnifeArms arms=new KnifeArms();
   public boolean drawEmptyArms(float equip,float swing) {
      net.nekoaug.modules.client.MmdPlayerModel cfg=settings();
      return model!=null && cfg!=null && cfg.isToggled() && cfg.selfModel.getValue() && cfg.firstPersonArms.getValue()
            && arms.emptyHand(model,modelDir,equip,swing);
   }
   public void drawKnifeArms(float[] pose,int parts,KnifeHull hull) {
      net.nekoaug.modules.client.MmdPlayerModel cfg=settings();
      if(model!=null && cfg!=null && cfg.isToggled() && cfg.selfModel.getValue() && cfg.firstPersonArms.getValue())
         arms.draw(model,modelDir,pose,parts,hull);
   }

   public PmxModel getModel() {
      return this.model;
   }

   public AnimationController getController() {
      return this.controller;
   }

   public BoneAnimator getAnimator() {
      return this.animator;
   }

   public float getScale() {
      return this.scale;
   }

   public void setScale(float value) {
      this.scale = value;
   }

   public boolean hasAnimation() {
      return this.controller != null && this.controller.isPlaying();
   }

   public float getAnimationFrame() {
      return this.controller == null ? 0.0F : this.controller.getFrame();
   }

   private float animationLength() {
      if (this.lastAnimationFile == null) {
         return 0.0F;
      }

      float f = 0.0F;

      for (VmdAnimation vmdanimation : this.animationList()) {
         for (VmdAnimation.BoneKeyframe vmdanimation$bonekeyframe : vmdanimation.boneKeyframes) {
            f = Math.max(f, vmdanimation$bonekeyframe.frame);
         }
      }

      return f;
   }

   private java.util.List<VmdAnimation> animationList() {
      java.util.List<VmdAnimation> list = new java.util.ArrayList<>();
      if (this.animation != null) {
         list.add(this.animation);
      }

      return list;
   }

   private VmdAnimation animation;

   public boolean loadFromPaths(String modelPath, String animationPath) {
      if (this.loading) {
         return false;
      }

      this.loading = true;

      try {
         if (modelPath == null || modelPath.trim().isEmpty()) {
            this.status = "model path is empty";
            return false;
         }

         File file = new File(modelPath.trim());
         if (!file.isFile()) {
            this.status = "not found: " + file.getAbsolutePath();
            System.out.println("[MMD] " + this.status);
            return false;
         }

         long l = System.currentTimeMillis();
         PmxModel pmxmodel = new PmxParser().parse(file);
         String scaleOverride = System.getProperty("nekoaug.mmd.scale");
         if (scaleOverride != null) {
            try {
               this.scale = Float.parseFloat(scaleOverride);
            } catch (NumberFormatException numberformatexception) {
               System.out.println("[MMD] bad scale override: " + scaleOverride);
            }
         }
         this.model = pmxmodel;
         this.controller = new AnimationController(pmxmodel);
         this.animator = new BoneAnimator(pmxmodel);
      this.morphApplier = new MmdMorphApplier(pmxmodel);
      this.stateAnimator = new MmdAnimator(pmxmodel);
      this.defaultAnimations = null;
      this.defaultAction = "";
         this.physics = new MmdPhysicsLite(pmxmodel);
         if (Boolean.getBoolean("nekoaug.mmd.noanim")) {
            this.animationEnabled = false;
            System.out.println("[MMD] animation disabled by -Dnekoaug.mmd.noanim");
         }
         if (Boolean.getBoolean("nekoaug.mmd.nophysics")) {
            this.physicsEnabled = false;
            System.out.println("[MMD] physics disabled by -Dnekoaug.mmd.nophysics");
         }
         this.lastModelFile = file;
         this.modelDir = file.getParentFile();
         this.animation = null;
         this.lastAnimationFile = null;
         if (animationPath != null && !animationPath.trim().isEmpty()) {
            File file1 = new File(animationPath.trim());
            if (!file1.isAbsolute() && this.modelDir != null) {
               file1 = new File(this.modelDir, animationPath.trim());
            }

            if (file1.isFile()) {
               this.animation = new VmdParser().parse(file1);
               this.lastAnimationFile = file1;
               this.controller.addAnimation(this.animation);
               this.controller.setSpeed(this.speed);
               this.controller.play();
            } else {
               System.out.println("[MMD] animation not found: " + file1.getAbsolutePath());
            }
         }

         this.lastUpdateNanos = System.nanoTime();
         this.status = String.format(
            Locale.ROOT,
            "loaded %s: %,d verts, %d indices, %d materials, %d bones, %d morphs, %d rigid, anim=%s (%d ms)",
            new Object[]{
               file.getName(),
               pmxmodel.vertices.size(),
               pmxmodel.indices.size(),
               pmxmodel.materials.size(),
               pmxmodel.bones.size(),
               pmxmodel.morphs.size(),
               pmxmodel.rigidBodies.size(),
               this.animation == null ? "none" : this.lastAnimationFile.getName() + " (" + this.animation.boneKeyframes.size() + " keys)",
               System.currentTimeMillis() - l
            }
         );
         System.out.println("[MMD] " + this.status);
         System.out.println("[MMD] textures=" + pmxmodel.textures.size() + " modelDir=" + this.modelDir);

         for (int t = 0; t < pmxmodel.textures.size(); t++) {
            System.out.println("[MMD] textureRef[" + t + "] " + pmxmodel.textures.get(t));
         }

         return true;
      } catch (Throwable throwable) {
         this.model = null;
         this.controller = null;
         this.animator = null;
      this.morphApplier = null;
      this.stateAnimator = null;
      this.playerContexts.clear();
         this.physics = null;
         this.animation = null;
         this.status = "load failed: " + throwable;
         System.out.println("[MMD] " + this.status);
         throwable.printStackTrace();
         return false;
      } finally {
         this.loading = false;
      }
   }

   public void unload() {
      this.model = null;
      this.controller = null;
      this.animator = null;
      this.morphApplier = null;
      this.stateAnimator = null;
      this.playerContexts.clear();
      this.physics = null;
      this.animation = null;
      this.status = "unloaded";
      MmdTextureCache.clear();
   }

   public boolean renderPlayer(EntityPlayer player, double x, double y, double z, float bodyYaw, float partialTicks) {
      try {
         return this.renderPlayerChecked(player, x, y, z, bodyYaw, partialTicks);
      } catch (Throwable throwable) {
         String name = player == null ? "null" : player.getClass().getName();

         if (!this.failedClasses.contains(name)) {
            this.failedClasses.add(name);
            System.out.println("[MMD] render failed for " + name + ": " + throwable);
         }

         return false;
      }
   }

   private boolean allowedForPlayer(boolean self) {
      String override = System.getProperty("nekoaug.mmd.otherplayers");
      if (!self && override != null && override.length() > 0) {
         return Boolean.parseBoolean(override);
      }

      net.nekoaug.modules.client.MmdPlayerModel settings = this.settings();
      if (settings == null) {
         return true;
      }

      try {
         return self ? settings.selfModel.getValue() : settings.otherPlayers.getValue();
      } catch (Throwable throwable) {
         return true;
      }
   }

   public boolean renderPlayerChecked(EntityPlayer player, double x, double y, double z, float bodyYaw, float partialTicks) {
      if (player != null && Boolean.getBoolean("nekoaug.mmd.debugplayers")) {
         String name = player.getClass().getSimpleName();
         Integer previous = (Integer)this.diagnosedClasses.put(name, Integer.valueOf(1));

         if (previous == null) {
            System.out.println("[MMD] first render for player class " + name + " self=" + (player == net.minecraft.client.Minecraft.getMinecraft().thePlayer));
         }
      }

      if (this.model == null || this.animator == null) {
         return false;
      }

      boolean self = player == net.minecraft.client.Minecraft.getMinecraft().thePlayer;
      if (!this.allowedForPlayer(self)) {
         return false;
      }


      MmdPlayerContext context = this.contextFor(player);
      this.stateAnimator = context.animator;
      this.defaultAction = context.action;
      this.lastSwinging = context.lastSwinging;
      this.lastUpdateNanos = context.lastUpdateNanos;
      this.measuredVelocity[0] = context.velocity[0];
      this.measuredVelocity[1] = context.velocity[1];
      this.measuredVelocity[2] = context.velocity[2];
      this.measuredSpeed = context.speed;
      this.lastMeasuredX = context.hasMeasured ? context.lastMeasuredX : Double.NaN;
      this.lastMeasuredY = context.hasMeasured ? context.lastMeasuredY : Double.NaN;
      this.lastMeasuredZ = context.hasMeasured ? context.lastMeasuredZ : Double.NaN;

      if (Boolean.getBoolean("nekoaug.debug.block") && player instanceof net.minecraft.client.entity.EntityPlayerSP) {
         net.minecraft.client.entity.EntityPlayerSP sp = (net.minecraft.client.entity.EntityPlayerSP)player;

         if (sp.getHeldItem() == null || !(sp.getHeldItem().getItem() instanceof net.minecraft.item.ItemSword)) {
            sp.inventory.setInventorySlotContents(0, new net.minecraft.item.ItemStack(net.minecraft.init.Items.diamond_sword));
            sp.inventory.currentItem = 0;
         }

         sp.setItemInUse(sp.getHeldItem(), 72000);
      }

      if (Boolean.getBoolean("nekoaug.debug.swing") && player instanceof net.minecraft.client.entity.EntityPlayerSP) {
         net.minecraft.client.entity.EntityPlayerSP sp = (net.minecraft.client.entity.EntityPlayerSP)player;

         if (sp.getHeldItem() == null) {
            sp.inventory.setInventorySlotContents(0, new net.minecraft.item.ItemStack(net.minecraft.init.Items.diamond_sword));
            sp.inventory.currentItem = 0;
         }

         long now = System.currentTimeMillis();

         if (now - this.lastDebugSwing > 1200L) {
            this.lastDebugSwing = now;
            sp.swingItem();
         }
      }

      if (Boolean.getBoolean("nekoaug.debug.walk") && player instanceof net.minecraft.client.entity.EntityPlayerSP) {
         net.minecraft.client.entity.EntityPlayerSP sp = (net.minecraft.client.entity.EntityPlayerSP)player;
         sp.moveEntity(0.035D, 0.0D, 0.02D);
         sp.rotationYaw += 0.9F;
      }

      long l = System.nanoTime();
      float f = (float)(l - this.lastUpdateNanos) / 1.0E9F;
      // Retain fractional time instead of freezing animation above 250 FPS.
      if (f < 0.004F) {
         f = 0.0F;
      } else {
         this.lastUpdateNanos = l;
         f = Math.min(f, 0.1F);
      }

      net.nekoaug.modules.client.MmdPlayerModel options=settings();
      boolean tracking=options==null || options.headTracking.getValue();
      float headYaw=lerpYaw(player.prevRotationYawHead,player.rotationYawHead,partialTicks);
      float pitch=self ? player.prevRotationPitchHead+(player.rotationPitchHead-player.prevRotationPitchHead)*partialTicks
                       : player.prevRotationPitch+(player.rotationPitch-player.prevRotationPitch)*partialTicks;
      if(self && player instanceof net.minecraft.client.entity.EntityPlayerSP && player.ticksExisted>1
            && (options==null || options.serverRotation.getValue()) && net.minecraft.client.Minecraft.getMinecraft().currentScreen==null) {
         net.minecraft.client.entity.EntityPlayerSP local=(net.minecraft.client.entity.EntityPlayerSP)player;
         headYaw=lerpYaw(local.prevReportedYaw,local.lastReportedYaw,partialTicks);
         pitch=local.prevReportedPitch+(local.lastReportedPitch-local.prevReportedPitch)*partialTicks;
      }
      net.minecraft.entity.EntityLivingBase base=player;
      if(player.ridingEntity instanceof net.minecraft.entity.EntityLivingBase) base=(net.minecraft.entity.EntityLivingBase)player.ridingEntity;
      bodyYaw=lerpYaw(base.prevRenderYawOffset,base.renderYawOffset,partialTicks);
      float relative=net.minecraft.util.MathHelper.wrapAngleTo180_float(headYaw-bodyYaw);
      float limit=base==player?75F:85F;
      relative=Math.max(-limit,Math.min(limit,relative));
      if(base!=player && Math.abs(relative)>50F) relative*=.8F;
      bodyYaw=headYaw-relative;
      this.currentBodyYaw = bodyYaw;
      this.measureVelocity(player, f, partialTicks);

      if (this.animationEnabled) {
         if (this.animation != null) {
            this.controller.setSpeed(this.speed);
            if (!this.controller.isPlaying()) {
               this.controller.play();
            }

            this.controller.update(f);
            float f1 = this.animationLength();
            if (f1 > 0.0F && this.loop) {
               float f2 = this.controller.getFrame();

               while (f2 > f1) {
                  f2 -= f1;
               }

               this.controller.setFrame(f2);
            }

            this.controller.applyAnimation();
         } else if (this.stateAnimator != null) {
            String action = MmdActionState.resolve(player, this.measuredSpeed);
            VmdAnimation animation = this.defaultAnimation(action);
            boolean swing = MmdActionState.isOneShot(action);

            if (animation != null) {
               this.stateAnimator.setAction(action, animation, !swing);

               if (!action.equals(this.defaultAction)) {
                  this.defaultAction = action;
                  System.out.println("[MMD] action -> " + action + (swing ? " (non-looping)" : ""));
               }
            }

            boolean swinging = player.isSwingInProgress;

            if (swinging && !this.lastSwinging && swing && this.stateAnimator != null) {
               this.stateAnimator.restart();
               this.swingCount++;

               if (this.swingCount <= 3L || this.swingCount % 50L == 0L) {
                  System.out.println("[MMD] swing #" + this.swingCount + " item=" + describeHeldItem(player));
               }
            }

            this.lastSwinging = swinging;

            this.stateAnimator.update(f, MmdActionState.speedFor(action, this.measuredSpeed) * this.speed, true);
            this.controller = this.stateAnimator.getController();
         }
      }

      if (player == net.minecraft.client.Minecraft.getMinecraft().thePlayer && this.physics != null && this.physicsEnabled) {
         this.physics.setExternalMotion(this.toModelSpaceX(player, bodyYaw), this.toModelSpaceY(player), this.toModelSpaceZ(player, bodyYaw));
         this.physics.setBodyYaw(bodyYaw);
         this.physics.step(f);
      }

      this.animator.updateBoneMatrices(tracking?relative:0,tracking?Math.max(-90F,Math.min(90F,pitch)):0);
      if (LEG_DEBUG) {
         legFrames++;
         if (legFrames % 60 == 0) {
            float[] legL = this.animator.getSkinMatrix(85);
            float[] legR = this.animator.getSkinMatrix(89);
            System.out.println("[MMD-LEG] frame=" + legFrames
                  + " left=(" + legL[12] + "," + legL[13] + "," + legL[14] + ")"
                  + " right=(" + legR[12] + "," + legR[13] + "," + legR[14] + ")");
         }
      }
      this.renderCalls++;
      if (this.renderCalls <= 3L || this.renderCalls % 400L == 0L) {
         System.out.println("[MMD] render #" + this.renderCalls
               + " frame=" + (this.controller == null ? 0.0F : this.controller.getFrame())
               + " scale=" + this.scale + " pos=" + (int)x + "," + (int)y + "," + (int)z
               + " players=" + this.getTrackedPlayerCount());
      }

      this.drawPose(player, x, y, z, bodyYaw, false);
      context.action = this.defaultAction;
      context.lastSwinging = this.lastSwinging;
      context.lastUpdateNanos = this.lastUpdateNanos;
      context.animator = this.stateAnimator;
      context.speed = this.measuredSpeed;
      context.velocity[0] = this.measuredVelocity[0];
      context.velocity[1] = this.measuredVelocity[1];
      context.velocity[2] = this.measuredVelocity[2];
      context.lastMeasuredX = this.lastMeasuredX;
      context.lastMeasuredY = this.lastMeasuredY;
      context.lastMeasuredZ = this.lastMeasuredZ;
      context.hasMeasured = !Double.isNaN(this.lastMeasuredX);
      return true;
   }

   // Only called synchronously after the main draw; the animator is shared across players.
   private static float lerpYaw(float previous,float current,float partial) {
      return previous+net.minecraft.util.MathHelper.wrapAngleTo180_float(current-previous)*partial;
   }

   public void drawPose(EntityPlayer player, double x, double y, double z, float bodyYaw, boolean shadow) {
      if(shadow) bodyYaw=this.currentBodyYaw;
      net.minecraft.client.renderer.GlStateManager.pushMatrix();
      try {
         net.minecraft.client.renderer.GlStateManager.translate(x + (double) this.offsetX, y + (double) this.offsetY, z + (double) this.offsetZ);
         net.minecraft.client.renderer.GlStateManager.rotate(-bodyYaw, 0.0F, 1.0F, 0.0F);
         net.minecraft.client.renderer.GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
         String faceOverride = System.getProperty("nekoaug.mmd.bodyyaw");

         if (faceOverride != null && !faceOverride.isEmpty()) {
            try {
               net.minecraft.client.renderer.GlStateManager.rotate(-Float.parseFloat(faceOverride), 0.0F, 1.0F, 0.0F);
            } catch (NumberFormatException numberFormatException) {
               ;
            }
         }

         float f3 = 0.086F * this.scale;
         net.minecraft.client.renderer.GlStateManager.scale(f3, f3, f3);
         if (shadow) {
            MmdRenderer.drawPrepared(this.model, this.modelDir, bodyYaw, this.scale);
         } else {
            float[] morphs = this.morphApplier == null ? null : this.morphApplier.update(this.controller);
            MmdRenderer.draw(this.model, this.animator, this.modelDir, bodyYaw, this.scale, morphs);
         }
         this.handItem.render(player, this.model, this.animator, this.scale);
      } finally {
         net.minecraft.client.renderer.GlStateManager.popMatrix();
      }
   }

   private static String describeHeldItem(EntityPlayer player) {
      net.minecraft.item.ItemStack stack = player.getHeldItem();

      if (stack == null || stack.getItem() == null) {
         return "none";
      }

      return stack.getItem().getUnlocalizedName() + "x" + stack.stackSize;
   }

   /** Tracks world velocity from position deltas, smoothed so per-frame jitter does not show. */
   private void measureVelocity(EntityPlayer player, float deltaTime, float partialTicks) {
      // Match the interpolated world position used by RenderManager, not 20 Hz jumps.
      double t = Math.max(0, Math.min(1, partialTicks));
      double x = player.lastTickPosX + (player.posX - player.lastTickPosX) * t;
      double y = player.lastTickPosY + (player.posY - player.lastTickPosY) * t;
      double z = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * t;

      if (deltaTime < 0.004F) {
         return;
      }

      if (Math.abs(x - lastMeasuredX) + Math.abs(y - lastMeasuredY) + Math.abs(z - lastMeasuredZ) > 4.0) {
         java.util.Arrays.fill(measuredVelocity, 0f);
         measuredSpeed = 0f;
      } else if (!Double.isNaN(this.lastMeasuredX)) {
         float vx = (float)((x - this.lastMeasuredX) / deltaTime);
         float vy = (float)((y - this.lastMeasuredY) / deltaTime);
         float vz = (float)((z - this.lastMeasuredZ) / deltaTime);
         float alpha = 1.0F - (float)Math.exp(-14.0F * deltaTime);
         this.measuredVelocity[0] += (vx - this.measuredVelocity[0]) * alpha;
         this.measuredVelocity[1] += (vy - this.measuredVelocity[1]) * alpha;
         this.measuredVelocity[2] += (vz - this.measuredVelocity[2]) * alpha;
         this.measuredSpeed = (float)Math.sqrt(this.measuredVelocity[0] * this.measuredVelocity[0]
               + this.measuredVelocity[2] * this.measuredVelocity[2]);
      }

      this.lastMeasuredX = x;
      this.lastMeasuredY = y;
      this.lastMeasuredZ = z;
   }

   private float unitsPerBlock() {
      return 1.0F / Math.max(0.01F, 0.086F * Math.abs(this.scale));
   }

   /** Converts the player's horizontal velocity into the model's local X axis. */
   private float toModelSpaceX(EntityPlayer player, float bodyYaw) {
      float[] v = this.localVelocity();
      return v[0];
   }

   private float toModelSpaceZ(EntityPlayer player, float bodyYaw) {
      float[] v = this.localVelocity();
      return v[1];
   }

   private float toModelSpaceY(EntityPlayer player) {
      return this.measuredVelocity[1] * this.unitsPerBlock();
   }

   /**
    * The model is rendered with rotate(-bodyYaw) followed by rotate(180), so world motion has to go
    * through the same rotation before it can drive cloth inertia.
    */
   private float[] localVelocity() {
      double theta = Math.toRadians(-this.currentBodyYaw + 180.0F);
      float cos = (float)Math.cos(theta);
      float sin = (float)Math.sin(theta);
      float dx = this.measuredVelocity[0] * this.unitsPerBlock();
      float dz = this.measuredVelocity[2] * this.unitsPerBlock();
      return new float[]{cos * dx + sin * dz, -sin * dx + cos * dz};
   }

   /** Lazily opens the bundled action animations and falls back to idle for missing actions. */
   private VmdAnimation defaultAnimation(String action) {
      if (this.defaultAnimations == null) {
         java.io.File directory = this.defaultAnimDirectory();
         this.defaultAnimations = new MmdAnimationSet(directory);
         System.out.println("[MMD] default animation dir=" + directory + " files=" + this.defaultAnimations.size());
      }

      VmdAnimation animation = this.defaultAnimations.get(action);

      if (animation == null && !"idle".equals(action)) {
         animation = this.defaultAnimations.get("idle");
      }

      return animation;
   }

   private java.io.File defaultAnimDirectory() {
      String override = System.getProperty("nekoaug.mmd.defaultanim");

      if (override != null && !override.isEmpty()) {
         return new java.io.File(override);
      }

      try {
         net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getMinecraft();

         if (minecraft != null && minecraft.mcDataDir != null) {
            return new java.io.File(minecraft.mcDataDir, "nekoaug/mmd/DefaultAnim");
         }
      } catch (Throwable throwable) {
         ;
      }

      return new java.io.File("nekoaug/mmd/DefaultAnim");
   }

   public String getAction() {
      return this.defaultAction;
   }

   public MmdAnimator getStateAnimator() {
      return this.stateAnimator;
   }
   public static void logStatus() {
      Minecraft minecraft = Minecraft.getMinecraft();
      System.out.println("[MMD] status=" + INSTANCE.status + " ready=" + INSTANCE.isReady() + " mc=" + (minecraft != null));
   }
}
