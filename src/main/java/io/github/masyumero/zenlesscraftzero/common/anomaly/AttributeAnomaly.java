package io.github.masyumero.zenlesscraftzero.common.anomaly;

import io.github.masyumero.zenlesscraftzero.ZCZLang;
import io.github.masyumero.zenlesscraftzero.api.anomaly.IAttributeAnomaly;
import io.github.masyumero.zenlesscraftzero.api.anomaly.IAttributeEffect;
import io.github.masyumero.zenlesscraftzero.api.lang.ILangEntry;
import io.github.masyumero.zenlesscraftzero.common.anomaly.effects.*;
import lombok.Getter;

@Getter
public enum AttributeAnomaly implements IAttributeAnomaly {
    NONE("none", null, null, 0xffffff, true),
    DISORDER("disorder", ZCZLang.ANOMALY_DISORDER, DisorderAttribute.INSTANCE, 0xffffff, true),
    PHYSICAL("physical", ZCZLang.ANOMALY_PHYSICAL, PhysicalAttribute.INSTANCE, 0xEDCC2C),
    FIRE("fire", ZCZLang.ANOMALY_FIRE, FireAttribute.INSTANCE, 0xFF5623),
    ICE("ice", ZCZLang.ANOMALY_ICE, IceAttribute.INSTANCE, 0x95EAE9),
    ELECTRIC("electric", ZCZLang.ANOMALY_ELECTRIC, ElectricAttribute.INSTANCE, 0x33B6FE),
    ETHER("ether", ZCZLang.ANOMALY_ETHER, EtherAttribute.INSTANCE, 0xFE427E),
    WIND("wind", ZCZLang.ANOMALY_WIND, WindAttribute.INSTANCE, 0xA6C5FD),
    VORTEX("vortex", ZCZLang.ANOMALY_VORTEX, VortexAttribute.INSTANCE, 0xA6C5FD, true);

    private final String id;
    private final ILangEntry langEntry;
    private final IAttributeEffect attributeEffect;
    private final int color;
    private final boolean special;

    AttributeAnomaly(String id, ILangEntry langEntry, IAttributeEffect attributeEffect, int color) {
        this(id, langEntry, attributeEffect, color, false);
    }

    AttributeAnomaly(String id, ILangEntry langEntry, IAttributeEffect attributeEffect, int color, boolean special) {
        this.id = id;
        this.langEntry = langEntry;
        this.attributeEffect = attributeEffect;
        this.color = color;
        this.special = special;
    }

    public static AttributeAnomaly getFromId(String id) {
        for (AttributeAnomaly anomaly : AttributeAnomaly.values()) {
            if (anomaly.id.equals(id)) return anomaly;
        }
        return null;
    }
}
