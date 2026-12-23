package than;

import java.util.Map;
import java.util.function.Function;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

public class ThanMod implements ModInitializer {
    static final ArmorMaterial MATERIAL = new ArmorMaterial(
            60,
            Map.of(ArmorType.HELMET, 5, ArmorType.CHESTPLATE, 12, ArmorType.LEGGINGS, 9, ArmorType.BOOTS, 4),
            25, SoundEvents.ARMOR_EQUIP_NETHERITE, 5.0F, 0.25F,
            ItemTags.REPAIRS_NETHERITE_ARMOR,
            ResourceKey.create(EquipmentAssets.ROOT_ID, id("than")));

    static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("than", path);
    }

    static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
    }

    static void add(ItemAttributeModifiers.Builder b, Holder<Attribute> attr, String name, double value, EquipmentSlotGroup slot) {
        b.add(attr, new AttributeModifier(id(name), value, AttributeModifier.Operation.ADD_VALUE), slot);
    }

    // Tang mau va giap that bang attribute, khong dung hieu ung
    static Item armor(String name, ArmorType type, EquipmentSlotGroup slot, int armor, int health) {
        ItemAttributeModifiers.Builder b = ItemAttributeModifiers.builder();
        String part = type.getName();
        add(b, Attributes.ARMOR, "armor_" + part, armor, slot);
        add(b, Attributes.ARMOR_TOUGHNESS, "tough_" + part, 5, slot);
        add(b, Attributes.KNOCKBACK_RESISTANCE, "kb_" + part, 0.25, slot);
        add(b, Attributes.MAX_HEALTH, "health_" + part, health, slot);
        return register(name, Item::new, new Item.Properties()
                .humanoidArmor(MATERIAL, type)
                .durability(type.getDurability(60))
                .attributes(b.build())
                .fireResistant());
    }

    @Override
    public void onInitialize() {
        Item[] items = {
            armor("than_helmet", ArmorType.HELMET, EquipmentSlotGroup.HEAD, 5, 8),
            armor("than_chestplate", ArmorType.CHESTPLATE, EquipmentSlotGroup.CHEST, 12, 16),
            armor("than_leggings", ArmorType.LEGGINGS, EquipmentSlotGroup.LEGS, 9, 10),
            armor("than_boots", ArmorType.BOOTS, EquipmentSlotGroup.FEET, 4, 6),
            register("than_sword", Item::new,
                    new Item.Properties().sword(ToolMaterial.NETHERITE, 15.0F, -2.0F).fireResistant()),
            register("than_axe", p -> new AxeItem(ToolMaterial.NETHERITE, 22.0F, -2.9F, p),
                    new Item.Properties().fireResistant())
        };
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(tab -> {
            for (Item item : items) tab.accept(item);
        });
    }
}
