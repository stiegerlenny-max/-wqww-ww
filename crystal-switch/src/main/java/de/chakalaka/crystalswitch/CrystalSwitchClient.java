package de.chakalaka.crystalswitch;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public final class CrystalSwitchClient implements ClientModInitializer {
    private static KeyBinding toggleKey;
    private static boolean enabled = true;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crystal_switch.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(CrystalSwitchClient::onEndTick);
    }

    private static void onEndTick(MinecraftClient client) {
        while (toggleKey.wasPressed()) {
            enabled = !enabled;
        }

        if (!enabled || client.player == null || client.world == null) return;
        if (!(client.crosshairTarget instanceof BlockHitResult hit)) return;
        if (client.crosshairTarget.getType() != HitResult.Type.BLOCK) return;
        if (!client.world.getBlockState(hit.getBlockPos()).isOf(Blocks.OBSIDIAN)) return;

        for (int slot = 0; slot < 9; slot++) {
            if (client.player.getInventory().getStack(slot).isOf(Items.END_CRYSTAL)) {
                client.player.getInventory().setSelectedSlot(slot);
                return;
            }
        }
    }
}
