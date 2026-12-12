package me.supersanta.essential_addons.mixins.feature.careful_drop;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.supersanta.essential_addons.feature.careful_break.CarefulDrop;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ContainerEntity.class)
public interface ContainerEntityMixin {
    @WrapOperation(
        method = "chestVehicleRemoved",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/Containers;dropContents(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/Container;)V"
        )
    )
    private void onDropContainerContents(
        Level level,
        Entity entity,
        Container container,
        Operation<Void> original
    ) {
        if (!CarefulDrop.carefullyDropContents(CarefulDrop.getVehicleDestroyingEntity(), level, entity, container)) {
            original.call(level, entity, container);
        }
    }
}
