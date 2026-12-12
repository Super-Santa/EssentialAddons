package me.supersanta.essential_addons.mixins.feature.public_commands;

import me.supersanta.essential_addons.EssentialSettings;
import net.casual.arcade.commands.utils.PermissionUtilsKt;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.commands.SaveAllCommand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

@Mixin(SaveAllCommand.class)
public class SaveAllCommandMixin {
    @ModifyArg(
        method = "register",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;requires(Ljava/util/function/Predicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;",
            remap = false
        )
    )
    private static Predicate<CommandSourceStack> getRequirements(Predicate<CommandSourceStack> predicate) {
        return PermissionUtilsKt.orRequires(
            predicate, PermissionPredicates.custom(_ -> EssentialSettings.commandPublicSaveAll, false)
        );
    }
}
