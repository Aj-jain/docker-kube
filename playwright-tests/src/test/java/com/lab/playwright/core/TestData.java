package com.lab.playwright.core;

import java.util.concurrent.ThreadLocalRandom;

public final class TestData {

    private TestData() {
    }

    /** e.g. "Owner" -> "Ownerqhzkta". Unique names keep parallel and repeated runs from colliding. */
    public static String unique(String prefix) {
        StringBuilder sb = new StringBuilder(prefix);
        for (int i = 0; i < 6; i++) {
            sb.append((char) ('a' + ThreadLocalRandom.current().nextInt(26)));
        }
        return sb.toString();
    }
}
