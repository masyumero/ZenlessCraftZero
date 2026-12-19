package io.github.masyumero.zenlesscraftzero.common.utils;

public class ZCZAnomalyUtil {

    public static int calcBuildup(int baseBuildup, int masterly, int buildupEfficiency, int buildupValue, int targetAnomalyResistance) {
        return 100 * masterly / 100 * (100 + buildupEfficiency + buildupValue) / 100 * (1 - targetAnomalyResistance);
    }
}
