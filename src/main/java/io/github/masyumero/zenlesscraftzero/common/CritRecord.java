package io.github.masyumero.zenlesscraftzero.common;

import net.minecraft.world.damagesource.DamageSource;

import java.util.ArrayList;
import java.util.List;

public class CritRecord {
    public static final List<DamageSource> DAMAGE_SOURCES = new ArrayList<>();

    public static boolean matches(DamageSource damageSource) {
        var match = DAMAGE_SOURCES.contains(damageSource);
        if (match) {
            DAMAGE_SOURCES.remove(damageSource);
        }
        return match;
    }
}
