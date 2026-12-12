package io.github.masyumero.zenlesscraftzero;

import io.github.masyumero.zenlesscraftzero.api.lang.ILangEntry;
import io.github.masyumero.zenlesscraftzero.common.utils.ZCZUtil;
import net.minecraft.Util;
import org.jetbrains.annotations.NotNull;

public enum ZCZLang implements ILangEntry {
    DISC_TWO_PIECE_TOOLTIP("disc", "two_piece_tooltip"),
    DISC_FOUR_PIECE_TOOLTIP("disc", "four_piece_tooltip"),

    DISC_STAT_MAIN("disc", "stat_main"),
    DISC_STAT_SUB("disc", "stat_sub"),
    DISC_STAT_EMPTY("disc", "stat_empty"),
    DISC_STAT_HP("disc", "stat_hp"),
    DISC_STAT_ATK("disc", "stat_atk"),
    DISC_STAT_DEF("disc", "stat_def"),
    DISC_STAT_HP_RATIO("disc", "stat_hp_ratio"),
    DISC_STAT_ATK_RATIO("disc", "stat_atk_ratio"),
    DISC_STAT_DEF_RATIO("disc", "stat_def_ratio"),
    DISC_STAT_CRIT_RATE("disc", "stat_crit_rate"),
    DISC_STAT_CRIT_DAMAGE("disc", "stat_crit_damage"),
    DISC_STAT_ANOMALY_PROFICIENCY("disc", "stat_anomaly_proficiency"),
    DISC_STAT_ANOMALY_MASTERY("disc", "stat_anomaly_masterly"),
    DISC_STAT_PEN_RATIO("disc", "stat_pen_ratio"),
    DISC_STAT_PEN("disc", "stat_pen"),
    DISC_STAT_PHYSICAL_DMG("disc", "stat_physical_dmg"),
    DISC_STAT_FIRE_DMG("disc", "stat_fire_dmg"),
    DISC_STAT_ICE_DMG("disc", "stat_ice_dmg"),
    DISC_STAT_ELECTRIC_DMG("disc", "stat_electric_dmg"),
    DISC_STAT_ETHER_DMG("disc", "stat_ether_dmg"),
    DISC_STAT_WIND_DMG("disc", "stat_wind_dmg"),

    ATTRIBUTE_CRIT_RATE("attribute", "crit_rate"),
    ATTRIBUTE_CRIT_DAMAGE("attribute", "crit_damage"),
    ATTRIBUTE_ANOMALY_PROFICIENCY("attribute", "anomaly_proficiency"),
    ATTRIBUTE_ANOMALY_MASTERY("attribute", "anomaly_mastery"),
    ATTRIBUTE_ANOMALY_RESISTANCE("attribute", "anomaly_resistance"),
    ATTRIBUTE_PEN("attribute", "pen"),
    ATTRIBUTE_PEN_RATIO("attribute", "pen_ratio"),
    ATTRIBUTE_PHYSICAL_DMG_BONUS("attribute", "physical_dmg_bonus"),
    ATTRIBUTE_FIRE_DMG_BONUS("attribute", "fire_dmg_bonus"),
    ATTRIBUTE_ICE_DMG_BONUS("attribute", "ice_dmg_bonus"),
    ATTRIBUTE_ELECTRIC_DMG_BONUS("attribute", "electric_dmg_bonus"),
    ATTRIBUTE_ETHER_DMG_BONUS("attribute", "ether_dmg_bonus"),
    ATTRIBUTE_WIND_DMG_BONUS("attribute", "wind_dmg_bonus"),

    ANOMALY_EFFECT_DISORDER("anomaly_effect", "disorder"),
    ANOMALY_DISORDER("anomaly", "disorder"),
    ANOMALY_EFFECT_PHYSICAL("anomaly_effect", "physical"),
    ANOMALY_PHYSICAL("anomaly", "physical"),
    ANOMALY_EFFECT_FIRE("anomaly_effect", "fire"),
    ANOMALY_FIRE("anomaly", "fire"),
    ANOMALY_EFFECT_ICE("anomaly_effect", "ice"),
    ANOMALY_EFFECT_ICE_SHATTER("anomaly_effect", "ice_shatter"),
    ANOMALY_ICE("anomaly", "ice"),
    ANOMALY_EFFECT_ELECTRIC("anomaly_effect", "electric"),
    ANOMALY_ELECTRIC("anomaly", "electric"),
    ANOMALY_EFFECT_ETHER("anomaly_effect", "ether"),
    ANOMALY_ETHER("anomaly", "ether"),
    ANOMALY_EFFECT_WIND("anomaly_effect", "wind"),
    ANOMALY_WIND("anomaly", "wind"),
    ANOMALY_VORTEX("anomaly_effect", "vortex"),
    ANOMALY_EFFECT_VORTEX("anomaly", "vortex"),

    ASTRAL_VOICE_TWO_PIECE_TOOLTIP("disc", "astral_voice_two_piece_tooltip"),
    ASTRAL_VOICE_FOUR_PIECE_TOOLTIP("disc", "astral_voice_four_piece_tooltip"),

    FREEDOM_BLUES_TWO_PIECE_TOOLTIP("disc", "freedom_blues_two_piece_tooltip"),
    FREEDOM_BLUES_FOUR_PIECE_TOOLTIP("disc", "freedom_blues_four_piece_tooltip"),
    ;

    private final String key;

    ZCZLang(String type, String path) {
        this(Util.makeDescriptionId(type, ZCZUtil.rl(path)));
    }

    ZCZLang(String key) {
        this.key = key;
    }

    @NotNull
    @Override
    public String getTranslationKey() {
        return key;
    }
}
