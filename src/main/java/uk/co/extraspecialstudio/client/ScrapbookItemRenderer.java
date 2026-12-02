package uk.co.extraspecialstudio.client;

import mod.azure.azurelib.common.model.AzBone;
import mod.azure.azurelib.common.render.AzRendererPipelineContext;
import mod.azure.azurelib.common.render.item.AzItemModelRenderer;
import mod.azure.azurelib.common.render.item.AzItemRenderer;
import mod.azure.azurelib.common.render.item.AzItemRendererConfig;
import mod.azure.azurelib.common.render.item.AzItemRendererPipeline;
import mod.azure.azurelib.common.render.item.AzItemRendererPipelineContext;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import uk.co.extraspecialstudio.Dead_letters;

import java.util.UUID;

public final class ScrapbookItemRenderer extends AzItemRenderer {
    private static final ResourceLocation SCRAPBOOK_TEXTURE = ResourceLocation.fromNamespaceAndPath(Dead_letters.MODID, "textures/item/scrapbook.png");

    public ScrapbookItemRenderer() {
        super(AzItemRendererConfig.builder(
                ResourceLocation.fromNamespaceAndPath(Dead_letters.MODID, "geo/scrapbook.geo.json"),
                SCRAPBOOK_TEXTURE
        ).setAnimatorProvider(ScrapbookItemAnimator::new)
                .setRenderType(RenderType.entityCutoutNoCull(SCRAPBOOK_TEXTURE))
                .setModelRenderer((pipeline, layerRenderer) -> new AzItemModelRenderer((AzItemRendererPipeline) pipeline, layerRenderer) {
                    @Override
                    public void renderRecursively(AzRendererPipelineContext<UUID, ItemStack> context, AzBone bone, boolean isReRender) {
                        if (context instanceof AzItemRendererPipelineContext itemCtx
                                && itemCtx.getTransformType() == ItemDisplayContext.GUI
                                && "book".equals(bone.getName())
                                && context.bakedModel() != null) {
                            float bookPosX = bone.getPosX();
                            AzBone spine = context.bakedModel().getBoneOrNull("spine");
                            AzBone topCover = context.bakedModel().getBoneOrNull("top cover");
                            float openProgress = spine != null
                                    ? Math.min(1.0F, Math.max(0.0F, Math.abs(spine.getRotZ()) / ((float) Math.PI / 2.0F)))
                                    : 0.0F;
                            float unfoldProgress = topCover != null
                                    ? Math.min(1.0F, Math.max(0.0F, Math.abs(topCover.getRotZ()) / (float) Math.toRadians(105.0D)))
                                    : 0.0F;
                            if (openProgress > 0.001F || Math.abs(bookPosX) > 0.001F) {
                                var pose = context.poseStack();
                                pose.pushPose();
                                float cy = 2.0F / 16.0F;
                                float scale = 1.0F - 0.24F * unfoldProgress;
                                pose.translate(0.0F, cy, 0.0F);
                                pose.scale(scale, scale, scale);
                                pose.translate(0.0F, -cy, 0.0F);
                                float dyPx = openProgress * (2.75F * (1.0F - unfoldProgress) - 0.75F * unfoldProgress);
                                pose.translate(-0.62F * openProgress / 16.0F, -dyPx / 16.0F, 0.0F);
                                super.renderRecursively(context, bone, isReRender);
                                pose.popPose();
                                return;
                            }
                        }
                        super.renderRecursively(context, bone, isReRender);
                    }
                })
                .build());
    }
}
