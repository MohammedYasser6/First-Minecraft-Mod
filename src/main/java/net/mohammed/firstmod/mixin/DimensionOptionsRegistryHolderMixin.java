package net.mohammed.firstmod.mixin;

import com.mojang.serialization.Lifecycle;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.dimension.DimensionOptions;
import net.minecraft.world.dimension.DimensionOptionsRegistryHolder;
import net.mohammed.firstmod.world.ModDimensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Minecraft calls every world with an extra dimension "experimental" and shows a warning when you open it.
// This says that the Corrupted Lands are fine. Dimensions from other mods still get the warning.
@Mixin(DimensionOptionsRegistryHolder.class)
public class DimensionOptionsRegistryHolderMixin {

    @Inject(method = "getLifecycle", at = @At("HEAD"), cancellable = true)
    private static void trustCorruptedLands(RegistryKey<DimensionOptions> key, DimensionOptions options, CallbackInfoReturnable<Lifecycle> cir) {
        if (key.getValue().equals(ModDimensions.CORRUPTED_LANDS_ID)) {
            cir.setReturnValue(Lifecycle.stable());
        }
    }

    // Don't judge by the number of dimensions. Each dimension is still checked by the method above
    @Redirect(method = "toConfig", at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/Lifecycle;experimental()Lcom/mojang/serialization/Lifecycle;", remap = false))
    private Lifecycle ignoreDimensionCount() {
        return Lifecycle.stable();
    }
}
