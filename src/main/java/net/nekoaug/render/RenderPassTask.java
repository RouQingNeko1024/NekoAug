package net.nekoaug.render;


import net.nekoaug.utils.render.ShaderRenderPass;
public interface RenderPassTask {
   void execute(ShaderRenderPass shaderRenderPass);
}
