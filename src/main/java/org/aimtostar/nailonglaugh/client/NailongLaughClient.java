package org.aimtostar.nailonglaugh.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import org.aimtostar.nailonglaugh.NailongLaugh;

/*? if fabric {*/
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
/*?}*/
/*? if fabric && >=26.1 {*/
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
/*?}*/
/*? if fabric && <26.1 {*/
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;*/
/*?}*/
/*? if >=26.1 {*/
import net.minecraft.resources.Identifier;
/*?}*/
/*? if forge {*/
/*import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
*//*?}*/
/*? if neoforge {*/
/*import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
*//*?}*/

public class NailongLaughClient /*? if fabric {*/ implements ClientModInitializer /*?}*/ {
    private static final String KEY_NAME = "key.nailonglaugh.toggle";
    private static final String CATEGORY_KEY = "key.category.nailonglaugh.nailong_laugh";

    /*? if fabric && >=26.1 {*/
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(NailongLaugh.MOD_ID, "nailong_laugh"));
    /*?}*/
    /*? if neoforge && >=26.1 {*/
    /*private static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(NailongLaugh.MOD_ID, "nailong_laugh"));*/
    /*?}*/
    /*? if <26.1 {*/
    /*private static final String CATEGORY = CATEGORY_KEY;*/
    /*?}*/

    /*? if >=26.3 {*/
    private static final InputConstants.Type KEY_TYPE = InputConstants.Type.KEYBOARD;
    /*?}*/
    /*? if <26.3 {*/
    /*private static final InputConstants.Type KEY_TYPE = InputConstants.Type.KEYSYM;*/
    /*?}*/

    private static KeyMapping toggleKey;

    /*? if fabric {*/
    @Override
    public void onInitializeClient() {
        bootstrap();

        toggleKey = registerKeyMapping(createKeyMapping());
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick());
    }
    /*?}*/

    /*? if fabric && >=26.1 {*/
    private static KeyMapping registerKeyMapping(final KeyMapping mapping) {
        return KeyMappingHelper.registerKeyMapping(mapping);
    }
    /*?}*/
    /*? if fabric && <26.1 {*/
    /*private static KeyMapping registerKeyMapping(final KeyMapping mapping) {
        return KeyBindingHelper.registerKeyBinding(mapping);
    }*/
    /*?}*/

    /*? if forge {*/
    /*public static void registerKeyMappings(final RegisterKeyMappingsEvent event) {
        toggleKey = createKeyMapping();
        event.register(toggleKey);
    }*/
    /*?}*/
    /*? if neoforge && >=26.1 {*/
    /*public static void registerKeyMappings(final RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        toggleKey = createKeyMapping();
        event.register(toggleKey);
    }*/
    /*?}*/
    /*? if neoforge && <26.1 {*/
    /*public static void registerKeyMappings(final RegisterKeyMappingsEvent event) {
        toggleKey = createKeyMapping();
        event.register(toggleKey);
    }*/
    /*?}*/

    /*? if forge {*/
    /*public static void onClientTick(final TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        tick();
    }*/
    /*?}*/
    /*? if neoforge {*/
    /*public static void onClientTick(final ClientTickEvent.Post event) {
        tick();
    }*/
    /*?}*/

    public static void bootstrap() {
        SyncConfig.load();
    }

    private static KeyMapping createKeyMapping() {
        return new KeyMapping(KEY_NAME, KEY_TYPE, InputConstants.KEY_N, CATEGORY);
    }

    private static void tick() {
        if (toggleKey != null) {
            while (toggleKey.consumeClick()) {
                NailongLaughController.INSTANCE.toggle();
            }
        }

        NailongLaughController.INSTANCE.tick();
        LaughAnimationManager.INSTANCE.tick();
    }
}
