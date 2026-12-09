package com.ledgerflow.generator;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Random;
import java.util.UUID;

public final class SyntheticDataGenerator {
    private SyntheticDataGenerator() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 3) {
            throw new IllegalArgumentException("Usage: SyntheticDataGenerator <output.csv> <count> <seed>");
        }
        int count = Integer.parseInt(args[1]);
        if (count < 0) {
            throw new IllegalArgumentException("count must not be negative");
        }
        generate(Path.of(args[0]), count, Long.parseLong(args[2]));
    }

    public static void generate(Path output, int count, long seed) throws IOException {
        if (count < 0) {
            throw new IllegalArgumentException("count must not be negative");
        }
        Random random = new Random(seed);
        try (BufferedWriter writer = Files.newBufferedWriter(output, StandardCharsets.UTF_8)) {
            writer.write("id,account_id,booked_on,amount,currency\n");
            for (int i = 0; i < count; i++) {
                UUID id = new UUID(random.nextLong(), random.nextLong());
                String account = "SYNTHETIC-" + random.nextInt(10_000);
                LocalDate date = LocalDate.of(2024, 1, 1).plusDays(random.nextInt(365));
                BigDecimal amount = BigDecimal.valueOf(random.nextInt(2_000_001) - 1_000_000L, 2);
                writer.write(id + "," + account + "," + date + "," + amount.toPlainString() + ",USD\n");
            }
        }
    }
}
