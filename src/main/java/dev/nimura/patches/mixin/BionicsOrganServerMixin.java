package dev.nimura.patches.mixin;

import net.minecraft.client.model.geom.PartPose;
import net.neoforged.fml.loading.FMLEnvironment;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Create Bionics 2.5.3: the organ mob's constructor sets a field to {@code PartPose.ZERO}, a class that only exists on
 * the client. On a dedicated server, creating or loading the mob throws {@code NoClassDefFoundError:
 * net/minecraft/client/model/geom/PartPose}: a server crash as soon as one spawns or a chunk with one loads. Found by
 * the Nimura test server (2026-12-14). The field ({@code headRot}) is only read by the client-side model.
 *
 * Fix: on a dedicated server the field stays null and the client class is never touched. On a client nothing changes.
 */
@Mixin(targets = "net.dshbwlto.createbionics.entity.custom.OrganEntity")
public abstract class BionicsOrganServerMixin {
    @Redirect(method = "<init>", require = 1, at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
            target = "Lnet/minecraft/client/model/geom/PartPose;ZERO:Lnet/minecraft/client/model/geom/PartPose;"))
    private static PartPose nimurapatches$clientOnlyPose() {
        return FMLEnvironment.dist.isClient() ? nimurapatches$zero() : null;
    }

    /** Separate method so the client class is only resolved when this runs, i.e. on a client. */
    @Unique
    private static PartPose nimurapatches$zero() {
        return PartPose.ZERO;
    }
}
