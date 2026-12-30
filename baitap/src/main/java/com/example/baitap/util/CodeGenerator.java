package com.example.baitap.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class CodeGenerator {
    private static final DateTimeFormatter TIME_FORMAT =DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private CodeGenerator() {

    }

    public static String customerCode(){
        return "CUS" + ThreadLocalRandom.current().nextInt(10_000_000, 100_000_000);
    }

    /** số tài khoản 10 chữ số **/
    public static String accountNumber(){
        return String.valueOf(ThreadLocalRandom.current().nextLong(1_000_000_000L, 10_000_000_000L));
    }

    /** mã giao dịch = TXN + thời gian + 3 số ngẫu nhiên, tối đa 23 ký tự (cột là varchar(30)) **/
    public static String transactionCode() {
        return "TXN" + LocalDateTime.now().format(TIME_FORMAT) + ThreadLocalRandom.current().nextInt(100, 1000); 
    }
    /** sinh mã cho tới khi trùng **/
    public static String unique(Supplier<String> generator, Predicate<String> exists) {
        String code;
        do {
            code = generator.get();
        } while (exists.test(code));
        return code;
    }
}
