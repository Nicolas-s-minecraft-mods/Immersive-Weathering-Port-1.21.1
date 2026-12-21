package com.ordana.immersive_weathering.neoforge;

import com.ordana.immersive_weathering.ImmersiveWeathering;
import com.ordana.immersive_weathering.data.block_growths.BlockGrowthHandler;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * NeoForge entry point of Immersive Weathering.
 */
@Mod(ImmersiveWeathering.MOD_ID)
public class ImmersiveWeatheringNeoForge {
    public static final String MOD_ID = ImmersiveWeathering.MOD_ID;

    public ImmersiveWeatheringNeoForge(IEventBus modBus) {
        ImmersiveWeathering.commonInit();
        NeoForge.EVENT_BUS.register(this);
        if (FMLEnvironment.getDist().isClient()) {
            modBus.addListener(ImmersiveWeatheringNeoForgeClient::registerClientExtensions);
        }
    }

    @SubscribeEvent
    public void onTagsUpdated(TagsUpdatedEvent event) {
        if (event instanceof TagsUpdatedEvent.ServerDataLoad) {
            BlockGrowthHandler.bindOwners();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        var ret = com.ordana.immersive_weathering.events.ModEvents.onBlockCLicked(event.getItemStack(),
                event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
        if (ret != InteractionResult.PASS) {
            event.setCanceled(true);
            event.setCancellationResult(ret);
        }
    }
}
