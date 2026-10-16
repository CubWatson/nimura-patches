package dev.nimura.patches.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * owo-lib 0.12.15.5-beta.1 on NeoForge 21.1.259+: nobody can join a world.
 *
 * <p>owo registers some payloads (e.g. Accessories' {@code accessories:main}, bundled in The Aether) with a
 * {@code SidedPacketCodec} placeholder that must be swapped for the real client/server codec. It does that with
 * {@code @ModifyReturnValue(at = @At(value = "RETURN", ordinal = 3))} on NeoForge's
 * {@code NetworkRegistry#getCodec(ResourceLocation, ConnectionProtocol, PacketFlow)}, i.e. on the 4th return
 * statement. NeoForge commit 0e98dad ("Enforce network setup payload directions and decoding limits", 21.1.259+)
 * added an early {@code return null;} at the top of that method, so ordinal 3 is now a {@code return null} and the
 * placeholder is returned unchanged. Its encode/decode throw "[owo] Sided Packet Codec has not been unpacked", which
 * kills the connection the moment the player joins (singleplayer and multiplayer); the client then hangs on the
 * disconnect screen.
 *
 * <p>Fix: unpack the placeholder on EVERY return of getCodec. The owo class is matched by name and its
 * {@code getCodec(PacketFlow)} is called through a cached MethodHandle, so there is no compile or runtime dependency
 * on owo. If owo already unpacked it (older NeoForge, or a fixed owo), the value is not the placeholder and this
 * changes nothing.
 */
@Mixin(targets = "net.neoforged.neoforge.network.registration.NetworkRegistry")
public abstract class OwoSidedCodecMixin {
    @Unique
    private static final String nimurapatches$OWO_SIDED = "io.wispforest.owo.network.neoforge.SidedPacketCodec";

    @Unique
    private static volatile MethodHandle nimurapatches$getCodec;

    @ModifyReturnValue(
            method = "getCodec(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/network/ConnectionProtocol;Lnet/minecraft/network/protocol/PacketFlow;)Lnet/minecraft/network/codec/StreamCodec;",
            at = @At("RETURN"),
            require = 1)
    private static StreamCodec<?, ?> nimurapatches$unpackOwoSidedCodec(StreamCodec<?, ?> codec, ResourceLocation id,
                                                                        ConnectionProtocol protocol, PacketFlow flow) {
        if (codec == null || !nimurapatches$OWO_SIDED.equals(codec.getClass().getName())) {
            return codec;
        }
        try {
            MethodHandle getCodec = nimurapatches$getCodec;
            if (getCodec == null) {
                getCodec = MethodHandles.publicLookup().findVirtual(codec.getClass(), "getCodec",
                        MethodType.methodType(StreamCodec.class, PacketFlow.class));
                nimurapatches$getCodec = getCodec;
            }
            return (StreamCodec<?, ?>) getCodec.invoke(codec, flow);
        } catch (Throwable t) {
            throw new IllegalStateException("[nimurapatches] could not unpack owo SidedPacketCodec for " + id, t);
        }
    }
}
