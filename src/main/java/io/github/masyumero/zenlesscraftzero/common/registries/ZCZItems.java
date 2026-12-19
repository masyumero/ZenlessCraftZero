package io.github.masyumero.zenlesscraftzero.common.registries;

import io.github.masyumero.zenlesscraftzero.ZenlessCraftZero;
import io.github.masyumero.zenlesscraftzero.api.equip.Rank;
import io.github.masyumero.zenlesscraftzero.api.equip.disc.DiscPartition;
import io.github.masyumero.zenlesscraftzero.api.equip.disc.DiscRank;
import io.github.masyumero.zenlesscraftzero.api.equip.disc.DiscSetting;
import io.github.masyumero.zenlesscraftzero.common.anomaly.AttributeAnomaly;
import io.github.masyumero.zenlesscraftzero.common.equip.disc.sets.DiscSet;
import io.github.masyumero.zenlesscraftzero.common.item.AttributeItem;
import io.github.masyumero.zenlesscraftzero.common.item.DiscItem;
import io.github.masyumero.zenlesscraftzero.common.item.RankItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class ZCZItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ZenlessCraftZero.MODID);
    public static final Map<DiscSetting, RegistryObject<Item>> DISCS = new HashMap<>();
    public static final Map<AttributeAnomaly, RegistryObject<Item>> ATTRIBUTES = new HashMap<>();

    static {
        for (DiscSet set : DiscSet.values()) {
            for (DiscRank rank : DiscRank.values()) {
                for (DiscPartition partition : DiscPartition.values()) {
                    DiscSetting setting = new DiscSetting(set, partition, rank);
                    DISCS.put(setting, registerDisc(setting));
                }
            }
        }
        for (AttributeAnomaly attributeAnomaly : AttributeAnomaly.values()) {
            if (!attributeAnomaly.isSpecial()) {
                ATTRIBUTES.put(attributeAnomaly, registerAttribute(attributeAnomaly));
            }
        }
    }

    public static final RegistryObject<Item> ICON = registerItem("icon", Item::new);
    public static final RegistryObject<Item> MOLDED_PLATING_AGENT = registerRankItem("molded_plating_agent", Rank.RANK_C);
    public static final RegistryObject<Item> CRYSTALLIZED_PLATING_AGENT = registerRankItem("crystallized_plating_agent", Rank.RANK_B);
    public static final RegistryObject<Item> ETHER_PLATING_AGENT = registerRankItem("ether_plating_agent", Rank.RANK_A);

    private static RegistryObject<Item> registerDisc(DiscSetting setting) {
        return ITEMS.register(setting.set().getId() + "_" + setting.partition().getSlotNumber() + "_" + setting.rank().getId(), () -> new DiscItem(setting));
    }

    private static RegistryObject<Item> registerAttribute(AttributeAnomaly attributeAnomaly) {
        return ITEMS.register(attributeAnomaly.getId(), () -> new AttributeItem(attributeAnomaly));
    }

    private static RegistryObject<Item> registerItem(String name, Function<Item.Properties, Item> item) {
        return ITEMS.register(name, () -> item.apply(new Item.Properties()));
    }

    private static RegistryObject<Item> registerRankItem(String name, Rank rank) {
        return ITEMS.register(name, () -> new RankItem(rank));
    }

    public static RegistryObject<Item> getDisc(DiscSetting setting) {
        return DISCS.get(setting);
    }

    public static RegistryObject<Item> getAttributeItem(AttributeAnomaly attributeAnomaly) {
        return ATTRIBUTES.get(attributeAnomaly);
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
