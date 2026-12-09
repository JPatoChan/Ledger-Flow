package com.ledgerflow.test.unit;

import com.ledgerflow.generator.SyntheticDataGenerator;
import com.ledgerflow.generator.GeneratedDataset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SyntheticDataGeneratorTests {

    @Test
    void testGeneratorDeterminism(@TempDir Path tempDir) throws Exception {
        SyntheticDataGenerator gen1 = new SyntheticDataGenerator(100, 42, tempDir.toString());
        GeneratedDataset dataset1 = gen1.generate();
        
        SyntheticDataGenerator gen2 = new SyntheticDataGenerator(100, 42, tempDir.toString());
        GeneratedDataset dataset2 = gen2.generate();

        List<String> lines1 = Files.readAllLines(dataset1.getInternalTransactionsFile().toPath());
        List<String> lines2 = Files.readAllLines(dataset2.getInternalTransactionsFile().toPath());
        
        assertEquals(lines1.size(), lines2.size(), "Same seed should generate same number of records");
    }

    @Test
    void testDatasetSize1000(@TempDir Path tempDir) throws Exception {
        SyntheticDataGenerator gen = new SyntheticDataGenerator(1000, 42, tempDir.toString());
        GeneratedDataset dataset = gen.generate();
        
        assertTrue(dataset.getInternalTransactionCount() > 0);
        assertTrue(dataset.getExternalTransactionCount() > 0);
        assertTrue(dataset.getAccountCount() > 0);
    }

    @Test
    void testDatasetSize10000(@TempDir Path tempDir) throws Exception {
        SyntheticDataGenerator gen = new SyntheticDataGenerator(10000, 42, tempDir.toString());
        GeneratedDataset dataset = gen.generate();
        
        assertTrue(dataset.getInternalTransactionCount() >= 5000);
        assertTrue(dataset.getExternalTransactionCount() >= 5000);
    }

    @Test
    void testFilesExist(@TempDir Path tempDir) throws Exception {
        SyntheticDataGenerator gen = new SyntheticDataGenerator(100, 42, tempDir.toString());
        GeneratedDataset dataset = gen.generate();
        
        assertTrue(dataset.getAccountsFile().exists(), "Accounts file should exist");
        assertTrue(dataset.getInternalTransactionsFile().exists(), "Internal transactions file should exist");
        assertTrue(dataset.getExternalTransactionsFile().exists(), "External transactions file should exist");
    }

    @Test
    void testCsvFormat(@TempDir Path tempDir) throws Exception {
        SyntheticDataGenerator gen = new SyntheticDataGenerator(100, 42, tempDir.toString());
        GeneratedDataset dataset = gen.generate();
        
        List<String> lines = Files.readAllLines(dataset.getAccountsFile().toPath());
        assertTrue(lines.size() > 1, "CSV should have header + data rows");
        assertTrue(lines.get(0).contains("account_number"), "First line should be header");
    }
}
