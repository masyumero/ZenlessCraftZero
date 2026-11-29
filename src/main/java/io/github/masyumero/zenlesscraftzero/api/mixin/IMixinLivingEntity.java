package io.github.masyumero.zenlesscraftzero.api.mixin;

import io.github.masyumero.zenlesscraftzero.api.anomaly.AnomalySource;

public interface IMixinLivingEntity {

    boolean zenless_zone_craft$hurt(AnomalySource source, float amount);
}
