package dev.nimura.patches.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.teammetallurgy.aquaculture.block.blockentity.TackleBoxBlockEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Aquaculture 2.7.22: a tackle box menu whose block entity wasn't found when the menu was created (opened in the same
 * moment the box is placed, or the box is gone by then) has {@code tackleBox == null}. {@code stillValid} then throws a
 * NullPointerException every tick ("Ticking player" crash), and {@code removed} throws on close. Found by the Nimura test
 * loop (block-screen check, 2026-12-14).
 *
 * Fix: such a menu is simply not valid any more (the game closes it), and closing it skips the box's close bookkeeping.
 * A normal tackle box is unaffected.
 */
@Mixin(targets = "com.teammetallurgy.aquaculture.inventory.container.TackleBoxContainer")
public abstract class AquacultureTackleBoxMixin {
    @Shadow public TackleBoxBlockEntity tackleBox;

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true, require = 1)
    private void nimurapatches$invalidWithoutBox(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (this.tackleBox == null) cir.setReturnValue(false);
    }

    @WrapWithCondition(method = "removed", require = 1, at = @At(value = "INVOKE",
            target = "Lcom/teammetallurgy/aquaculture/block/blockentity/TackleBoxBlockEntity;stopOpen(Lnet/minecraft/world/entity/player/Player;)V"))
    private boolean nimurapatches$stopOpenIfPresent(TackleBoxBlockEntity box, Player player) {
        return box != null;
    }
}
