package net.mohammed.firstmod.event;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Box;
import net.mohammed.firstmod.entity.custom.RafeekEntity;

// Nobody can break the arena while Rafeek is alive
public class ArenaProtection {
    public static void register() {
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (player.isCreative() || world.getEntitiesByClass(RafeekEntity.class, new Box(pos).expand(80),
                    rafeek -> rafeek.isAlive() && rafeek.protects(pos)).isEmpty()) {
                return true;
            }
            player.sendMessage(Text.translatable("message.firstmod.arena_protected").formatted(Formatting.LIGHT_PURPLE), true);
            return false;
        });
    }
}
