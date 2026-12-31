package net.minecraft.client.renderer.entity.layers;

import net.airplus.via.ViaOffhandBridge;
import net.airplus.via.ViaOffhandState;
import net.airplus.via.ViaModernItemUsePhysics;
import net.airplus.via.ViaModernShieldRenderer;
import net.airplus.via.ViaModernWeaponRenderer;

import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class LayerHeldItem implements LayerRenderer {
   private final RendererLivingEntity livingEntityRenderer;

   @Override
   public boolean shouldCombineTextures() {
      return false;
   }

   @Override
   public void doRenderLayer(EntityLivingBase entity, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      renderLeftItem(entity, f3);
      ItemStack heldItem = entity.getHeldItem();
      if (heldItem != null) {
         GlStateManager.pushMatrix();
         if (this.livingEntityRenderer.getMainModel().isChild) {
            float f8 = 0.5F;
            GlStateManager.translate(0.0F, 0.625F, 0.0F);
            GlStateManager.rotate(-20.0F, -1.0F, 0.0F, 0.0F);
            GlStateManager.scale(f8, f8, f8);
         }

         ((ModelBiped)this.livingEntityRenderer.getMainModel()).postRenderArm(0.0625F);
         GlStateManager.translate(-0.0625F, 0.4375F, 0.0625F);
         if (entity instanceof EntityPlayer && ((EntityPlayer)entity).fishEntity != null) {
            heldItem = new ItemStack(Items.fishing_rod, 0);
         }

         Item item = heldItem.getItem();
         Minecraft minecraft = Minecraft.getMinecraft();
         if (item instanceof ItemBlock && Block.getBlockFromItem(item).getRenderType() == 2) {
            GlStateManager.translate(0.0F, 0.1875F, -0.3125F);
            GlStateManager.rotate(20.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(45.0F, 0.0F, 1.0F, 0.0F);
            float f9 = 0.375F;
            GlStateManager.scale(-f9, -f9, f9);
         }

         if (entity.isSneaking()) {
            GlStateManager.translate(0.0F, 0.203125F, 0.0F);
         }

         if (entity != minecraft.thePlayer || !(entity instanceof EntityPlayer)
               || !net.nekoaug.ClientManagers.moduleManager.cs2ka.renderThirdPerson((EntityPlayer)entity, heldItem)) {
            renderRightItem(minecraft.getItemRenderer(), entity, heldItem, ItemCameraTransforms.TransformType.THIRD_PERSON, f3);
         }
         GlStateManager.popMatrix();
      }
   }

   public LayerHeldItem(RendererLivingEntity rendererLivingEntity) {
      this.livingEntityRenderer = rendererLivingEntity;
   }
    private void renderRightItem(net.minecraft.client.renderer.ItemRenderer renderer, EntityLivingBase entity, ItemStack stack,
                                  ItemCameraTransforms.TransformType transform, float partialTicks) {
        if (ViaOffhandBridge.active() && ViaModernItemUsePhysics.isShield(stack)) {
            // Undo only native LayerHeldItem's translations, retaining its posed right arm.
            if (entity.isSneaking()) GlStateManager.translate(0F, -.203125F, 0F);
            GlStateManager.translate(.0625F, -.4375F, -.0625F);
            ViaModernShieldRenderer.handAnchor(false);
            ViaModernShieldRenderer.renderThirdPerson(entity, stack, false);
        } else if (ViaOffhandBridge.active() && entity instanceof EntityPlayer && ViaModernWeaponRenderer.handles(stack)) {
            if (entity.isSneaking()) GlStateManager.translate(0F, -.203125F, 0F);
            GlStateManager.translate(.0625F, -.4375F, -.0625F);
            ViaModernShieldRenderer.handAnchor(false);
            ViaModernWeaponRenderer.renderThirdPerson((EntityPlayer)entity, stack, false, partialTicks);
        } else renderer.renderItem(entity, stack, transform);
    }

    private void renderLeftItem(EntityLivingBase entity, float partialTicks) {
        if (!ViaOffhandBridge.active() || !(entity instanceof EntityPlayer)
                || !(livingEntityRenderer.getMainModel() instanceof ModelBiped)) return;
        ItemStack stack = ViaOffhandState.get((EntityPlayer) entity);
        if (stack == null) return;
        ModelBiped model = (ModelBiped) livingEntityRenderer.getMainModel();
        GlStateManager.pushMatrix();
        try {
            if (model.isChild) {
                GlStateManager.translate(0.0F, 0.625F, 0.0F);
                GlStateManager.rotate(-20.0F, -1.0F, 0.0F, 0.0F);
                GlStateManager.scale(0.5F, 0.5F, 0.5F);
            }
            float armX = model.bipedLeftArm.rotationPointX;
            try {
                if (model instanceof net.minecraft.client.model.ModelPlayer
                        && ((net.minecraft.client.model.ModelPlayer) model).hasSmallArms()) {
                    model.bipedLeftArm.rotationPointX -= 1.0F;
                }
                model.bipedLeftArm.postRender(0.0625F);
            } finally {
                model.bipedLeftArm.rotationPointX = armX;
            }
            if (ViaModernItemUsePhysics.isShield(stack)) {
                ViaModernShieldRenderer.handAnchor(true);
                ViaModernShieldRenderer.renderThirdPerson(entity, stack, true);
                return;
            }
            if (ViaModernWeaponRenderer.handles(stack)) {
                ViaModernShieldRenderer.handAnchor(true);
                ViaModernWeaponRenderer.renderThirdPerson((EntityPlayer)entity, stack, true, partialTicks);
                return;
            }
            GlStateManager.translate(0.0625F, 0.4375F, 0.0625F);
            if (stack.getItem() instanceof ItemBlock
                    && Block.getBlockFromItem(stack.getItem()).getRenderType() == 2) {
                GlStateManager.translate(0.0F, 0.1875F, -0.3125F);
                GlStateManager.rotate(20.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(-45.0F, 0.0F, 1.0F, 0.0F);
                GlStateManager.scale(-0.375F, -0.375F, 0.375F);
            }
            if (entity.isSneaking()) GlStateManager.translate(0.0F, 0.203125F, 0.0F);
            Minecraft.getMinecraft().getItemRenderer().renderItem(entity, stack,
                    ItemCameraTransforms.TransformType.THIRD_PERSON);
        } finally {
            GlStateManager.popMatrix();
        }
    }
}
