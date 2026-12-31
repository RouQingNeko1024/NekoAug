package net.nekoaug.modules.render;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.MultiOptionSetting;
import net.nekoaug.render.ObjModelLoader;
import net.nekoaug.settings.options.ModelRendererTargetOption;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.settings.BooleanValue;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;

public class ModelRenderer extends Module implements TickListener {
   public final BooleanValue renderArmor;
   private final MultiOptionSetting targets;
   private boolean modelLoadPending;

   public ModelRenderer() {
       super("ModelRenderer", "ModellZeichner", new Color(255, 234, 140), Categorys.RENDER);
      this.renderArmor = new BooleanValue(this, "RenderArmor", false);
      this.targets = new MultiOptionSetting(this, "Targets", ModelRendererTargetOption.values());
      this.modelLoadPending = false;
   }

   public void onEnable() {
      GlStateManager.bindTexture(GL11.glGenTextures());
      String str = "amongus.mtl";
      ObjModelLoader.loadObjModel("amongus.obj", str);
      this.modelLoadPending = true;
   }

   public void onDisable() {
      this.modelLoadPending = false;
   }

   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)40);
   }

   public void onTick2() {
      if (this.modelLoadPending) {
         this.modelLoadPending = false;
         ObjModelLoader.compileDisplayLists();
      }
   }

   public boolean shouldRenderCustomModel(Entity entity) {
      if (!this.isToggled()) {
         return false;
      } else if (!(entity instanceof EntityPlayer)) {
         return false;
      } else {
         return entity instanceof EntityPlayerSP && ModelRendererTargetOption.ME.isSelected() ? true : ModelRendererTargetOption.PLAYERS.isSelected();
      }
   }

}
