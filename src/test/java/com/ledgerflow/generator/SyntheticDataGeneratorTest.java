package com.ledgerflow.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.ledgerflow.batch.TransactionParser;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SyntheticDataGeneratorTest {
    @TempDir Path temp;

    @Test
    void generatesDeterministicValidData() throws Exception {
        Path first = temp.resolve("first.csv");
        Path second = temp.resolve("second.csv");
        SyntheticDataGenerator.generate(first, 100, 42);
        SyntheticDataGenerator.generate(second, 100, 42);
        assertEquals(Files.readString(first), Files.readString(second));
        var lines = Files.readAllLines(first);
        assertEquals(101, lines.size());
        var parser = new TransactionParser();
        lines.stream().skip(1).forEach(parser::parse);
        assertThrows(IllegalArgumentException.class, () -> SyntheticDataGenerator.generate(first, -1, 42));
    }
}
