package pl.dripauto;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class DripAuto implements ClientModInitializer {
    // ustawienia w tickach (20 ticków = 1 sekunda), 1 = najszybciej
    public static int placeDelay = 1; // czas po położeniu dripstone zanim klapa się otworzy
    public static int openDelay  = 3; // jak długo klapa jest otwarta (dripstone spada)
    public static int closeDelay = 1; // czas po zamknięciu zanim położy nowy dripstone

    private static boolean running = false;
    private static int state = 0, timer = 0;
    private static BlockPos target;
    private static KeyBinding menuKey, toggleKey;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.dripauto.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "category.dripauto"));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.dripauto.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.dripauto"));
        ClientTickEvents.END_CLIENT_TICK.register(DripAuto::tick);
    }

    private static void msg(MinecraftClient c, String s) {
        if (c.player != null) c.player.sendMessage(Text.literal("[DripAuto] " + s), true);
    }

    private static void tick(MinecraftClient c) {
        while (menuKey.wasPressed()) c.setScreen(new DripScreen());

        while (toggleKey.wasPressed()) {
            if (running) {
                running = false;
                msg(c, "OFF");
            } else if (c.world != null && c.crosshairTarget instanceof BlockHitResult hit
                    && c.crosshairTarget.getType() == HitResult.Type.BLOCK
                    && c.world.getBlockState(hit.getBlockPos()).getBlock() instanceof TrapdoorBlock) {
                target = hit.getBlockPos();
                state = 0;
                timer = 0;
                running = true;
                msg(c, "ON");
            } else {
                msg(c, "Patrz na klape (drewniana, gorna polowa) i wcisnij G");
            }
        }

        if (!running || c.player == null || c.world == null || c.interactionManager == null) return;
        if (c.currentScreen != null) return;
        if (!(c.world.getBlockState(target).getBlock() instanceof TrapdoorBlock)) {
            running = false;
            msg(c, "Klapa zniknela - OFF");
            return;
        }
        if (timer > 0) { timer--; return; }

        Vec3d center = Vec3d.ofCenter(target);
        switch (state) {
            case 0 -> { // połóż dripstone pod klapą
                int slot = -1;
                for (int i = 0; i < 9; i++)
                    if (c.player.getInventory().getStack(i).isOf(Items.POINTED_DRIPSTONE)) { slot = i; break; }
                if (slot < 0) {
                    running = false;
                    msg(c, "Brak dripstone na pasku - OFF");
                    return;
                }
                c.player.getInventory().selectedSlot = slot;
                BlockHitResult h = new BlockHitResult(center.add(0, -0.5, 0), Direction.DOWN, target, false);
                c.interactionManager.interactBlock(c.player, Hand.MAIN_HAND, h);
                c.player.swingHand(Hand.MAIN_HAND);
                state = 1;
                timer = Math.max(0, placeDelay - 1);
            }
            case 1 -> { // otwórz klapę -> dripstone spada
                toggle(c, center);
                state = 2;
                timer = Math.max(0, openDelay - 1);
            }
            default -> { // zamknij klapę
                toggle(c, center);
                state = 0;
                timer = Math.max(0, closeDelay - 1);
            }
        }
    }

    private static void toggle(MinecraftClient c, Vec3d center) {
        BlockHitResult h = new BlockHitResult(center, Direction.UP, target, false);
        c.interactionManager.interactBlock(c.player, Hand.MAIN_HAND, h);
    }
}
