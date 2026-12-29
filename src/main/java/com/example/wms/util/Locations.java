package com.example.wms.util;

import java.util.List;

/**
 * 预置库位。第一版不单独做库位管理模块。
 */
public final class Locations {

    public static final List<String> ALL = List.of(
            "A-01-01",
            "A-01-02",
            "A-02-01",
            "A-02-02",
            "B-01-01",
            "B-01-02",
            "B-02-01",
            "B-02-02");

    private Locations() {
    }

    public static boolean contains(String location) {
        return ALL.contains(location);
    }
}
