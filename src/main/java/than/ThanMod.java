package than;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Rarity;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

public class ThanMod implements ModInitializer {
    // mon do -> danh sach phu phep "id=cap,..."
    static final Map<Item, String> ITEMS = new LinkedHashMap<>();

    static ArmorMaterial material(String asset) {
        return new ArmorMaterial(60,
                Map.of(ArmorType.HELMET, 5, ArmorType.CHESTPLATE, 12, ArmorType.LEGGINGS, 9, ArmorType.BOOTS, 4),
                25, SoundEvents.ARMOR_EQUIP_NETHERITE, 5.0F, 0.25F,
                ItemTags.REPAIRS_NETHERITE_ARMOR,
                ResourceKey.create(EquipmentAssets.ROOT_ID, id(asset)));
    }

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
    static Item armor(String prefix, ArmorType type, EquipmentSlotGroup slot, int armor, int health) {
        String part = type.getName();
        String name = prefix + "_" + part;
        ItemAttributeModifiers.Builder b = ItemAttributeModifiers.builder();
        add(b, Attributes.ARMOR, "armor_" + part, armor, slot);
        add(b, Attributes.ARMOR_TOUGHNESS, "tough_" + part, 5, slot);
        add(b, Attributes.KNOCKBACK_RESISTANCE, "kb_" + part, 0.25, slot);
        add(b, Attributes.MAX_HEALTH, "health_" + part, health, slot);
        Item.Properties props = new Item.Properties()
                .humanoidArmor(material(prefix), type)
                .durability(type.getDurability(60))
                .attributes(b.build())
                .rarity(Rarity.EPIC)
                .fireResistant();
        // Giap nguc kiem luon elytra
        if (type == ArmorType.CHESTPLATE) props.component(DataComponents.GLIDER, Unit.INSTANCE);
        return register(name, Item::new, props);
    }

    static void set(String prefix, float sword, float axe, String... ench) {
        ITEMS.put(armor(prefix, ArmorType.HELMET, EquipmentSlotGroup.HEAD, 5, 16), ench[0]);
        ITEMS.put(armor(prefix, ArmorType.CHESTPLATE, EquipmentSlotGroup.CHEST, 12, 32), ench[1]);
        ITEMS.put(armor(prefix, ArmorType.LEGGINGS, EquipmentSlotGroup.LEGS, 9, 20), ench[2]);
        ITEMS.put(armor(prefix, ArmorType.BOOTS, EquipmentSlotGroup.FEET, 4, 12), ench[3]);
        ITEMS.put(register(prefix + "_sword", Item::new, new Item.Properties()
                .sword(ToolMaterial.NETHERITE, sword, -2.0F).rarity(Rarity.EPIC).fireResistant()), ench[4]);
        ITEMS.put(register(prefix + "_axe", p -> new AxeItem(ToolMaterial.NETHERITE, axe, -2.9F, p),
                new Item.Properties().rarity(Rarity.EPIC).fireResistant()), ench[5]);
    }

    @Override
    public void onInitialize() {
        set("than", 65.0F, 85.0F,
                "minecraft:protection=10,minecraft:respiration=5,minecraft:aqua_affinity=1,minecraft:unbreaking=10,minecraft:mending=1,than:ngan_ha=5",
                "minecraft:protection=10,minecraft:thorns=5,minecraft:unbreaking=10,minecraft:mending=1,than:ngan_ha=5",
                "minecraft:protection=10,minecraft:swift_sneak=5,minecraft:unbreaking=10,minecraft:mending=1,than:ngan_ha=5,than:tinh_tu=5",
                "minecraft:protection=10,minecraft:feather_falling=10,minecraft:depth_strider=3,minecraft:soul_speed=5,minecraft:unbreaking=10,minecraft:mending=1,than:ngan_ha=5,than:tinh_tu=5,than:trong_luc=5",
                "minecraft:sharpness=10,minecraft:looting=6,minecraft:sweeping_edge=5,minecraft:fire_aspect=5,minecraft:unbreaking=10,minecraft:mending=1,than:sao_bang=5",
                "minecraft:sharpness=10,minecraft:efficiency=10,minecraft:fortune=5,minecraft:unbreaking=10,minecraft:mending=1,than:sao_bang=5");
        set("quy", 75.0F, 95.0F,
                "minecraft:protection=10,minecraft:respiration=5,minecraft:aqua_affinity=1,minecraft:unbreaking=10,minecraft:mending=1,than:cuong_no=5,than:loi_dia_nguc=1,than:gai_dia_nguc=5",
                "minecraft:protection=10,minecraft:thorns=5,minecraft:unbreaking=10,minecraft:mending=1,than:cuong_no=5,than:loi_dia_nguc=1,than:gai_dia_nguc=5",
                "minecraft:protection=10,minecraft:swift_sneak=5,minecraft:unbreaking=10,minecraft:mending=1,than:cuong_no=5,than:loi_dia_nguc=1,than:gai_dia_nguc=5",
                "minecraft:protection=10,minecraft:feather_falling=10,minecraft:depth_strider=3,minecraft:soul_speed=5,minecraft:unbreaking=10,minecraft:mending=1,than:cuong_no=5,than:loi_dia_nguc=1,than:gai_dia_nguc=5",
                "minecraft:sharpness=10,minecraft:looting=6,minecraft:sweeping_edge=5,minecraft:fire_aspect=5,minecraft:unbreaking=10,minecraft:mending=1,than:doat_hon=5",
                "minecraft:sharpness=10,minecraft:efficiency=10,minecraft:fortune=5,minecraft:unbreaking=10,minecraft:mending=1,than:doat_hon=5");

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(tab -> {
            var lookup = tab.getContext().holders().lookupOrThrow(Registries.ENCHANTMENT);
            ITEMS.forEach((item, list) -> {
                ItemStack stack = new ItemStack(item);
                for (String entry : list.split(",")) {
                    String[] kv = entry.split("=");
                    stack.enchant(lookup.getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, Identifier.parse(kv[0]))),
                            Integer.parseInt(kv[1]));
                }
                tab.accept(stack);
            });
        });
    }
}
