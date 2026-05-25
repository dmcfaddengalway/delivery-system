package com.dmcf.deliverysystem.common.util;

import com.dmcf.deliverysystem.common.constants.DriverRegion;

import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.isNull;

public class CollectionUtils {

    public static <T> boolean isNullOrEmpty(List<T> list) {
        return isNull(list) || list.isEmpty();
    }

    public static List<DriverRegion> convertStringToDriverRegions(List<String> regions) {
        if (regions == null || regions.isEmpty()) {
            return new ArrayList<>();
        }

        return regions.stream()
                .map(region -> DriverRegion.valueOf(region.toUpperCase()))
                .toList();
    }
}
