package com.ledgerflow.web;

import com.ledgerflow.generator.GeneratedDataset;
import com.ledgerflow.generator.SyntheticDataGenerator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/generator")
public class DataGeneratorController {

    @PostMapping("/create-dataset")
    public ResponseEntity<Map<String, Object>> generateDataset(
            @RequestParam(defaultValue = "1000") int size,
            @RequestParam(defaultValue = "42") long seed) {
        try {
            String outputDir = Files.createTempDirectory("ledgerflow_dataset_").toString();
            SyntheticDataGenerator generator = new SyntheticDataGenerator(size, seed, outputDir);
            GeneratedDataset dataset = generator.generate();

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("datasetSize", size);
            response.put("seed", seed);
            response.put("outputDirectory", outputDir);
            response.put("accountsFile", dataset.getAccountsFile().getAbsolutePath());
            response.put("internalTransactionsFile", dataset.getInternalTransactionsFile().getAbsolutePath());
            response.put("externalTransactionsFile", dataset.getExternalTransactionsFile().getAbsolutePath());
            response.put("accountCount", dataset.getAccountCount());
            response.put("internalTransactionCount", dataset.getInternalTransactionCount());
            response.put("externalTransactionCount", dataset.getExternalTransactionCount());

            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
}
