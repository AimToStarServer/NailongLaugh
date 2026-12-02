package org.aimtostar.nailonglaugh;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
/*? if forgeLike {*/
/*import org.aimtostar.nailonglaugh.client.NailongLaughClient;*/
/*?}*/

/*? if fabric {*/
import net.fabricmc.api.ModInitializer;
/*?}*/
/*? if forge {*/
/*import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
*//*?}*/
/*? if neoforge {*/
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
*//*?}*/

/*? if forge {*/
/*@Mod(NailongLaugh.MOD_ID)
*//*?}*/
/*? if neoforge {*/
/*@Mod(NailongLaugh.MOD_ID)
*//*?}*/
public class NailongLaugh /*? if fabric {*/ implements ModInitializer /*?}*/ {
    public static final String MOD_ID = "nailonglaugh";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /*? if forge {*/
    /*public NailongLaugh() {
        if (isClient()) {
            NailongLaughClient.bootstrap();

            IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
            modEventBus.addListener(NailongLaughClient::registerKeyMappings);
            MinecraftForge.EVENT_BUS.addListener(NailongLaughClient::onClientTick);
        }

        LOGGER.info("NailongLaugh initialized (Forge)");
    }
    *//*?}*/

    /*? if neoforge {*/
    /*public NailongLaugh(final IEventBus modEventBus) {
        if (isClient()) {
            NailongLaughClient.bootstrap();

            modEventBus.addListener(NailongLaughClient::registerKeyMappings);
            NeoForge.EVENT_BUS.addListener(NailongLaughClient::onClientTick);
        }

        LOGGER.info("NailongLaugh initialized (NeoForge)");
    }
    *//*?}*/

    /*? if fabric {*/
    @Override
    public void onInitialize() {
        LOGGER.info("NailongLaugh initialized (Fabric)");
    }
    /*?}*/

    /*? if forge {*/
    /*private static boolean isClient() {
        return FMLEnvironment.dist.isClient();
    }*/
    /*?}*/
    /*? if neoforge && >=26.1 {*/
    /*private static boolean isClient() {
        return FMLEnvironment.getDist().isClient();
    }*/
    /*?}*/
    /*? if neoforge && <26.1 {*/
    /*private static boolean isClient() {
        return FMLEnvironment.dist.isClient();
    }*/
    /*?}*/
}
