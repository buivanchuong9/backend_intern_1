package com.example.baitap.util;

import java.util.concurrent.ThreadLocalRandom;

public final class CodeGenerator {
    private CodeGenerator() {
    }

    public static String customerCode() {
        return "CUS" + ThreadLocalRandom.current().nextInt(10_000_000, 100_000_0000);
    }
}
