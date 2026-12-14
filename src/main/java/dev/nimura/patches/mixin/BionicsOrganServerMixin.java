package dev.nimura.patches.mixin;

import org.spongepowered.asm.mixin.Mixin;

/**
 * Create Bionics 2.5.3: the organ mob's constructor sets a field to {@code PartPose.ZERO}, a class that only exists on
 * the client. On a dedicated server, creating or loading the mob throws {@code NoClassDefFoundError:
 * net/minecraft/client/model/geom/PartPose}: a server crash as soon as one spawns or a chunk with one loads. Found by
 * the Nimura test server (2026-12-14). The field ({@code headRot}) is only read by the client-side model.
 *
 * This mixin is intentionally empty: it only makes Mixin hand the class to {@link dev.nimura.patches.NimuraMixinPlugin#postApply}, which
 * replaces that one instruction with {@code null} on a dedicated server. (A normal {@code @Redirect} can't be used: its
 * handler has to name PartPose, and Mixin then fails to load that client class on the server.) Clients are unchanged.
 */
@Mixin(targets = "net.dshbwlto.createbionics.entity.custom.OrganEntity")
public abstract class BionicsOrganServerMixin {
}
