package cz.pramcraft.pramfrost;

import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = PramFrost.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(PramFrost.ICE_ARROW_ENTITY.get(), ctx -> new Renderer<>(ctx, "ice_arrow"));
        e.registerEntityRenderer(PramFrost.EMBER_ARROW_ENTITY.get(), ctx -> new Renderer<>(ctx, "ember_arrow"));
    }

    public static class Renderer<T extends net.minecraft.world.entity.projectile.AbstractArrow> extends ArrowRenderer<T> {
        private final ResourceLocation tex;
        public Renderer(EntityRendererProvider.Context ctx, String name) { super(ctx); tex = PramFrost.id("textures/entity/" + name + ".png"); }
        @Override public ResourceLocation getTextureLocation(T e) { return tex; }
    }
}
