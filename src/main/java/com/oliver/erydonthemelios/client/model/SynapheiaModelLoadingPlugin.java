package com.oliver.erydonthemelios.client.model;

import com.oliver.erydonthemelios.ErydonThemelios;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.fabricmc.fabric.api.client.model.loading.v1.PreparableModelLoadingPlugin;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public final class SynapheiaModelLoadingPlugin
        implements PreparableModelLoadingPlugin<SynapheiaManifest.Prepared> {
    private static final Identifier CTM_PHASE = new Identifier(ErydonThemelios.MOD_ID, "synapheia_ctm");

    public static void register() {
        PreparableModelLoadingPlugin.register(SynapheiaModelLoadingPlugin::load,
                new SynapheiaModelLoadingPlugin());
    }

    /** Only placed Themelios models with active rules belong to Synapheia. */
    public static boolean ownsCtmModel(Identifier modelId) {
        if (!(modelId instanceof ModelIdentifier placedModel)
                || !ErydonThemelios.MOD_ID.equals(placedModel.getNamespace())
                || "inventory".equals(placedModel.getVariant())) {
            return false;
        }
        Identifier blockId = new Identifier(placedModel.getNamespace(), placedModel.getPath());
        return !SynapheiaService.current().rulesFor(blockId).isEmpty();
    }

    public static CompletableFuture<SynapheiaManifest.Prepared> load(ResourceManager manager, Executor executor) {
        long startedNanos = System.nanoTime();
        SynapheiaMetrics.event("resource_reload_phase", SynapheiaMode.SYNAPHEIA, 0L, fields(
                "phase", "ctm_rule_prepare", "state", "start", "duration_ns", 0L
        ));
        return CompletableFuture.supplyAsync(() -> {
            try {
                SynapheiaManifest.Prepared prepared = SynapheiaManifest.load(manager);
                return prepared.withDuration(System.nanoTime() - startedNanos);
            } catch (RuntimeException exception) {
                String reason = exception.getMessage() == null || exception.getMessage().isBlank()
                        ? exception.getClass().getSimpleName()
                        : exception.getMessage();
                SynapheiaMetrics.event("ctm_rule_parsed", SynapheiaMode.SYNAPHEIA, 0L, fields(
                        "rule_id", "<active-resource-stack>", "method", "unknown", "status", "rejected",
                        "reason", reason
                ));
                ErydonThemelios.LOGGER.error("[{}] Synapheia cannot load the active CTM rules: {}", ErydonThemelios.MOD_ID, reason);
                throw exception;
            }
        }, executor);
    }

    @Override
    public void onInitializeModelLoader(SynapheiaManifest.Prepared prepared,
                                        ModelLoadingPlugin.Context pluginContext) {
        SynapheiaService.Snapshot snapshot = SynapheiaService.publish(prepared);
        pluginContext.modifyModelAfterBake().register(CTM_PHASE,
                (model, context) -> wrapModel(context.id(), model, snapshot));
    }

    static BakedModel wrapModel(Identifier id, BakedModel model, SynapheiaService.Snapshot snapshot) {
        model = CylinderCapGeometry.repair(id, model);
        if (model == null || !(id instanceof ModelIdentifier modelId)
                || !ErydonThemelios.MOD_ID.equals(modelId.getNamespace())) return model;
        Identifier blockId = new Identifier(modelId.getNamespace(), modelId.getPath());
        if ("inventory".equals(modelId.getVariant())) {
            var groutRule = snapshot.groutRuleFor(blockId);
            return groutRule == null ? model : new SynapheiaGroutPreviewModel(model, groutRule);
        }
        return snapshot.rulesFor(blockId).isEmpty() ? model
                : new SynapheiaRepeatBakedModel(model, modelId, blockId, snapshot);
    }

    private static Map<String, Object> fields(Object... entries) {
        Map<String, Object> fields = new LinkedHashMap<>();
        for (int index = 0; index < entries.length; index += 2) {
            fields.put((String) entries[index], entries[index + 1]);
        }
        return fields;
    }
}
