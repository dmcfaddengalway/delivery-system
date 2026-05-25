package com.dmcf.deliverysystem.util;

import java.util.List;

import static java.util.Objects.isNull;

public class CollectionUtils {

    public static <T> boolean isNullOrEmpty(List<T> list) {
        return isNull(list) || list.isEmpty();
    }
}
