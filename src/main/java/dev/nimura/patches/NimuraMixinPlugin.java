package dev.nimura.patches;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.FMLEnvironment;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Mixin config plugin for edits a normal mixin can't express without naming a class that doesn't exist on that side.
 * Works on the raw bytecode only, so no client class is ever loaded on a server.
 */
public class NimuraMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOG = LoggerFactory.getLogger("nimurapatches");
    private static final String BIONICS_ORGAN = "net.dshbwlto.createbionics.entity.custom.OrganEntity";
    private static final String PART_POSE = "net/minecraft/client/model/geom/PartPose";

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String targetClassName, String mixinClassName) { return true; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (!BIONICS_ORGAN.equals(targetClassName) || FMLEnvironment.dist.isClient()) return;
        int replaced = 0;
        for (MethodNode m : targetClass.methods) {
            if (!"<init>".equals(m.name)) continue;
            for (AbstractInsnNode insn : m.instructions.toArray()) {
                if (insn.getOpcode() == Opcodes.GETSTATIC && insn instanceof FieldInsnNode f && PART_POSE.equals(f.owner)) {
                    m.instructions.set(insn, new InsnNode(Opcodes.ACONST_NULL));   // headRot = null instead of PartPose.ZERO
                    replaced++;
                }
            }
        }
        if (replaced == 1) LOG.info("Create Bionics organ: removed the client-only PartPose access for the dedicated server");
        else LOG.warn("Create Bionics organ: expected 1 PartPose access in the constructor, found {}; the mod may have changed", replaced);
    }
}
