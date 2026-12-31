package net.airplus.via;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.ResourceLocation;

/** Active packs override equivalent legacy textures; new assets retain their supplemental art. */
public final class ViaModernTextureResolver {
    private static final String[] COLORS={"white","orange","magenta","light_blue","yellow","lime","pink","gray","light_gray","cyan","purple","blue","brown","green","red","black"};
    private static final String[] WOODS={"oak","spruce","birch","jungle","acacia","dark_oak"};
    private static final Map<String,String> LEGACY=legacyAliases();
    private static final Map<ResourceLocation,ResourceLocation> SELECTED=new HashMap<ResourceLocation,ResourceLocation>();
    private static List<IResourcePack> activePacks=Collections.emptyList();

    /** Resource reloads must not retain a sprite or an old pack's presence after F3+T. */
    public static void beginReload() {
        SELECTED.clear();
        List<IResourcePack> packs=new ArrayList<IResourcePack>();
        ResourcePackRepository repository=Minecraft.getMinecraft().getResourcePackRepository();
        if(repository!=null) {
            // Vanilla appends server packs after the selected list, making them highest priority.
            IResourcePack server=repository.getResourcePackInstance();
            if(server!=null)packs.add(server);
            List<ResourcePackRepository.Entry> selected=repository.getRepositoryEntries();
            for(int i=selected.size()-1;i>=0;i--)packs.add(selected.get(i).getResourcePack());
        }
        activePacks=packs;
    }

    public static ResourceLocation select(ResourceLocation supplemental) {
        ResourceLocation selected=SELECTED.get(supplemental);
        if(selected==null) {
            selected=select(supplemental,activePacks);
            SELECTED.put(supplemental,selected);
        }
        return selected;
    }

    /** Packs are ordered highest first; aliases must never reverse the user's pack priority. */
    static ResourceLocation select(ResourceLocation supplemental,List<IResourcePack> packs) {
        if(!"airplus".equals(supplemental.getResourceDomain()) || !(supplemental.getResourcePath().startsWith("modern/")||supplemental.getResourcePath().startsWith("modern_block_items/")))return supplemental;
        List<ResourceLocation> choices=candidates(supplemental);
        for(IResourcePack pack:packs)for(ResourceLocation candidate:choices) {
            ResourceLocation file=new ResourceLocation(candidate.getResourceDomain(),"textures/"+candidate.getResourcePath()+".png");
            if(pack.resourceExists(file))return candidate;
        }
        return supplemental;
    }

    public static void register(TextureMap map,ResourceLocation supplemental) {
        map.registerSprite(supplemental);
        ResourceLocation selected=select(supplemental);
        if(!selected.equals(supplemental))map.registerSprite(selected);
    }

    public static TextureAtlasSprite sprite(TextureMap map,ResourceLocation supplemental) {
        TextureAtlasSprite selected=map.getAtlasSprite(select(supplemental).toString());
        return selected==map.getMissingSprite()?map.getAtlasSprite(supplemental.toString()):selected;
    }

    static List<ResourceLocation> candidates(ResourceLocation supplemental) {
        Set<ResourceLocation> result=new LinkedHashSet<ResourceLocation>();result.add(supplemental);
        String source=supplemental.getResourcePath();
        String path=source.substring(source.startsWith("modern_block_items/")?"modern_block_items/".length():"modern/".length());
        boolean block=path.startsWith("blocks/")||path.startsWith("block/");
        boolean item=path.startsWith("items/")||path.startsWith("item/");
        String name=(block||item)?path.substring(path.indexOf('/')+1):path;
        if(block) {
            String legacy=LEGACY.containsKey(name)?LEGACY.get(name):name;
            result.add(new ResourceLocation("minecraft","blocks/"+legacy));
            result.add(new ResourceLocation("minecraft","blocks/"+name));
            result.add(new ResourceLocation("minecraft","block/"+name));
        } else {
            result.add(new ResourceLocation("minecraft","items/"+name));
            result.add(new ResourceLocation("minecraft","item/"+name));
        }
        return new ArrayList<ResourceLocation>(result);
    }

    private static Map<String,String> legacyAliases() {
        Map<String,String> map=new HashMap<String,String>();
        for(String color:COLORS) {
            String old=color.equals("light_gray")?"silver":color;
            map.put(color+"_wool","wool_colored_"+old);
            map.put(color+"_terracotta","hardened_clay_stained_"+old);
            map.put(color+"_stained_glass","glass_"+old);
            map.put(color+"_stained_glass_pane_top","glass_pane_top_"+old);
        }
        for(String wood:WOODS) {
            map.put(wood+"_planks","planks_"+wood);
            map.put(wood+"_log","log_"+wood);
            map.put(wood+"_log_top","log_"+wood+"_top");
            map.put(wood+"_leaves","leaves_"+wood);
            map.put(wood+"_sapling","sapling_"+wood);
        }
        String[][] aliases={
            {"grass_block_top","grass_top"},{"grass_block_side","grass_side"},
            {"grass_block_side_overlay","grass_side_overlay"},{"grass_block_snow","grass_side_snowed"},
            {"dirt_path_top","grass_path_top"},{"dirt_path_side","grass_path_side"},
            {"bricks","brick"},{"nether_bricks","nether_brick"},{"stone_bricks","stonebrick"},
            {"mossy_stone_bricks","stonebrick_mossy"},{"cracked_stone_bricks","stonebrick_cracked"},
            {"chiseled_stone_bricks","stonebrick_carved"},{"mossy_cobblestone","cobblestone_mossy"},
            {"smooth_stone","stone_slab_top"},{"smooth_stone_slab_side","stone_slab_side"},
            {"cut_sandstone","sandstone_smooth"},{"chiseled_sandstone","sandstone_carved"},
            {"cut_red_sandstone","red_sandstone_smooth"},{"chiseled_red_sandstone","red_sandstone_carved"},
            {"lily_pad","waterlily"},{"short_grass","tallgrass"},
            {"tall_grass_top","double_plant_grass_top"},{"tall_grass_bottom","double_plant_grass_bottom"},
            {"large_fern_top","double_plant_fern_top"},{"large_fern_bottom","double_plant_fern_bottom"},
            {"red_bed_head_up","bed_head_top"},{"red_bed_head_east","bed_head_side"},
            {"red_bed_head_west","bed_head_side"},{"bed_head_north","bed_head_end"},
            {"red_bed_foot_up","bed_feet_top"},{"red_bed_foot_east","bed_feet_side"},
            {"red_bed_foot_west","bed_feet_side"},{"red_bed_foot_south","bed_feet_end"},
            {"bed_down","bed_feet"}
        };
        for(String[] alias:aliases)map.put(alias[0],alias[1]);
        return map;
    }

    /** Use the same texture selection for generated GUI, held, dropped, and frame item models. */
    public void stitch(net.minecraft.client.renderer.texture.TextureMap event) {
        beginReload();
    }

    public void bake(net.minecraft.util.IRegistry registry) {
        for (ModelResourceLocation location : ViaModernItemModels.modernLocations()) {
            if (!"airplus".equals(location.getResourceDomain())) continue;
            try {
                IBakedModel original = (IBakedModel) registry.getObject(location);
                if (original == null || original.isBuiltInRenderer()) continue;
                IBakedModel wrapped = ViaModernWeaponModel.wrap(location, original, Minecraft.getMinecraft().getResourceManager());
                if (wrapped != original) registry.putObject(location, wrapped);
            } catch (Exception ex) { ViaClient.LOGGER.warn("Keeping original weapon model " + location, ex); }
        }
        ViaModernItemModels.bakeSpecialBlockItems(registry);
    }
}
