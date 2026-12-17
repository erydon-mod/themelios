package com.oliver.erydonthemelios.client.model;

import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Identifier;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** Reuses ERYDON's verified terrain POM bridge when both mods are installed. */
final class ErydonTiledRelief {
    private static final Transport TRANSPORT = bind();

    private ErydonTiledRelief() { }

    static boolean supportsContext(RenderContext context) {
        if (TRANSPORT == null) return false;
        try {
            return (boolean) TRANSPORT.supportsContext().invokeExact(context);
        } catch (RuntimeException | Error failure) {
            throw failure;
        } catch (Throwable failure) {
            throw new IllegalStateException("Could not read ERYDON Tiled shader support", failure);
        }
    }

    static short renderType(Identifier stockSprite, SynapheiaGrout grout, int orientation) {
        try {
            return (short) TRANSPORT.renderType().invokeExact(stockSprite, grout.ordinal(), orientation);
        } catch (RuntimeException | Error failure) {
            throw failure;
        } catch (Throwable failure) {
            throw new IllegalStateException("Could not pair the Tiled stone and grout materials", failure);
        }
    }

    static void emit(QuadEmitter emitter, short renderType) {
        if (renderType == 0) {
            emitter.emit();
            return;
        }
        try {
            TRANSPORT.emit().invokeExact(emitter, renderType);
        } catch (RuntimeException | Error failure) {
            throw failure;
        } catch (Throwable failure) {
            throw new IllegalStateException("Could not emit a Tiled material pair", failure);
        }
    }

    private static Transport bind() {
        if (!FabricLoader.getInstance().isModLoaded("erydon")) return null;
        try {
            Class<?> api = Class.forName("com.oliver.erydon.client.pom.InlaySubstrateTransport", false,
                    ErydonTiledRelief.class.getClassLoader());
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            return new Transport(
                    lookup.findStatic(api, "supportsTileLocalContext",
                            MethodType.methodType(boolean.class, RenderContext.class)),
                    lookup.findStatic(api, "tiledRenderType",
                            MethodType.methodType(short.class, Identifier.class, int.class, int.class)),
                    lookup.findStatic(api, "emitTileLocal",
                            MethodType.methodType(void.class, QuadEmitter.class, short.class)));
        } catch (ReflectiveOperationException | LinkageError unsupported) {
            // Standalone and older ERYDON builds retain the shared visible grout geometry.
            return null;
        }
    }

    private record Transport(MethodHandle supportsContext, MethodHandle renderType, MethodHandle emit) { }
}
