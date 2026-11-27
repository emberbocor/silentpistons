package io.github.emberbocor.silentpistons;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

@Mod(SilentPistons.MODID)
public class SilentPistons {
    public static final String MODID = "silentpistons";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SilentPistons(IEventBus modEventBus, ModContainer modContainer) {
    }
}
