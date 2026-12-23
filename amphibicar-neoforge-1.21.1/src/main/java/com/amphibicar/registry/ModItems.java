package com.amphibicar.registry;

import com.amphibicar.AmphibiCarMod;
import com.amphibicar.item.AmphibiousCarItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(AmphibiCarMod.MODID);

    public static final DeferredItem<AmphibiousCarItem> AMPHIBIOUS_CAR =
            ITEMS.register("amphibious_car", () ->
                    new AmphibiousCarItem(new Item.Properties().stacksTo(1)));

    private ModItems() {}
}
