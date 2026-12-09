package com.ledgerflow.web;

import com.ledgerflow.transaction.InternalTransactionRepository;
import com.ledgerflow.transaction.ExternalTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
public class TransactionsController {
    private final InternalTransactionRepository internalRepository;
    private final ExternalTransactionRepository externalRepository;

    public TransactionsController(InternalTransactionRepository internalRepository,
                                 ExternalTransactionRepository externalRepository) {
        this.internalRepository = internalRepository;
        this.externalRepository = externalRepository;
    }

    @GetMapping("/internal")
    public ResponseEntity<?> getInternalTransactions(
            @RequestParam(required = false) UUID accountId,
            @PageableDefault(size = 50) Pageable pageable) {
        if (accountId != null) {
            return ResponseEntity.ok(internalRepository.findByAccountId(accountId, pageable));
        }
        return ResponseEntity.ok(internalRepository.findAll(pageable));
    }

    @GetMapping("/external")
    public ResponseEntity<?> getExternalTransactions(
            @RequestParam(required = false) UUID accountId,
            @PageableDefault(size = 50) Pageable pageable) {
        if (accountId != null) {
            return ResponseEntity.ok(externalRepository.findByAccountId(accountId, pageable));
        }
        return ResponseEntity.ok(externalRepository.findAll(pageable));
    }
}
