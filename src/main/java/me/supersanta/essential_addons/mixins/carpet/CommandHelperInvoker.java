package me.supersanta.essential_addons.mixins.carpet;

import carpet.utils.CommandHelper;
import net.minecraft.server.permissions.PermissionSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CommandHelper.class)
public interface CommandHelperInvoker {
    @Invoker("canUseCommand")
    static boolean ea_canUseCommand(PermissionSet permissions, Object commandLevel) {
        throw new AssertionError();
    }
}
