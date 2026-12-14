package smuggle;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class SmuggleMod implements ModInitializer {
    public static final Item BLUE_CRYSTAL = item("blue_crystal", new Item(new Item.Settings()));
    public static final Item LIQUID_CRYSTAL = item("liquid_crystal", new Item(new Item.Settings()));
    public static final Item TRUCK_ITEM = item("truck", new TruckItem(new Item.Settings().maxCount(1)));
    public static final Block CUSTOMS_POST = Registry.register(Registries.BLOCK, id("customs_post"),
            new CustomsBlock(AbstractBlock.Settings.create().strength(2.0f)));
    public static final Item CUSTOMS_ITEM = item("customs_post", new BlockItem(CUSTOMS_POST, new Item.Settings()));
    public static final EntityType<TruckEntity> TRUCK = Registry.register(Registries.ENTITY_TYPE, id("truck"),
            EntityType.Builder.create(TruckEntity::new, SpawnGroup.MISC).dimensions(2.2f, 2.0f).build("truck"));

    static Identifier id(String path) {
        return Identifier.of("smuggle", path);
    }

    private static Item item(String name, Item item) {
        return Registry.register(Registries.ITEM, id(name), item);
    }

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(TRUCK, TruckEntity.attributes());
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> {
            entries.add(BLUE_CRYSTAL);
            entries.add(LIQUID_CRYSTAL);
            entries.add(TRUCK_ITEM);
            entries.add(CUSTOMS_ITEM);
        });
    }
}
