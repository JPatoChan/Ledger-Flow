package com.ledgerflow.reconciliation;

import com.ledgerflow.transaction.InternalTransaction;
import com.ledgerflow.transaction.InternalTransactionRepository;
import com.ledgerflow.transaction.ExternalTransaction;
import com.ledgerflow.transaction.ExternalTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReconciliationService {
    private final InternalTransactionRepository internalRepository;
    private final ExternalTransactionRepository externalRepository;
    private final ReconciliationResultRepository reconciliationRepository;
    
    private final BigDecimal amountTolerance;
    private final int dateTolerance;

    public ReconciliationService(InternalTransactionRepository internalRepository,
                                ExternalTransactionRepository externalRepository,
                                ReconciliationResultRepository reconciliationRepository) {
        this.internalRepository = internalRepository;
        this.externalRepository = externalRepository;
        this.reconciliationRepository = reconciliationRepository;
        this.amountTolerance = BigDecimal.valueOf(0.01);
        this.dateTolerance = 2;
    }

    public void reconcileAllAccounts() {
        var internalTxns = internalRepository.findAll();
        var externalTxns = externalRepository.findAll();
        
        var internalsByAccountAndRef = internalTxns.stream()
            .collect(Collectors.groupingBy(t -> new AccountRef(t.getAccount().getId(), t.getBusinessRef())));
        
        var externalsByAccountAndRef = externalTxns.stream()
            .collect(Collectors.groupingBy(t -> new AccountRef(t.getAccount().getId(), t.getStatementRef())));

        Set<AccountRef> processedRefs = new HashSet<>();

        for (var entry : internalsByAccountAndRef.entrySet()) {
            AccountRef accountRef = entry.getKey();
            List<InternalTransaction> internals = entry.getValue();
            List<ExternalTransaction> externals = externalsByAccountAndRef.getOrDefault(accountRef, List.of());
            processedRefs.add(accountRef);

            reconcileTransactionGroup(accountRef.accountId, internals, externals);
        }

        for (var entry : externalsByAccountAndRef.entrySet()) {
            if (!processedRefs.contains(entry.getKey())) {
                reconcileUnmatchedExternal(entry.getKey().accountId, entry.getValue());
            }
        }
    }

    private void reconcileTransactionGroup(UUID accountId, List<InternalTransaction> internals,
                                          List<ExternalTransaction> externals) {
        Map<ExternalTransaction, Boolean> matchedExternals = new HashMap<>();
        externals.forEach(e -> matchedExternals.put(e, false));

        for (InternalTransaction internal : internals) {
            ExternalTransaction matchedExternal = null;
            ReconciliationStatus status = ReconciliationStatus.MISSING_EXTERNAL;
            String explanation = "No matching external transaction found";
            BigDecimal discrepancy = null;
            String discrepancyCurrency = null;
            LocalDate dateDiff = null;

            // Find the best matching external transaction (exact or near match with discrepancy)
            MatchResult bestMatch = null;
            ExternalTransaction bestMatchExternal = null;
            
            for (ExternalTransaction external : externals) {
                if (!matchedExternals.get(external)) {
                    var matchResult = compareTransactions(internal, external);
                    if (matchResult.matched) {
                        // Perfect match found
                        matchedExternal = external;
                        status = matchResult.status;
                        explanation = matchResult.explanation;
                        discrepancy = matchResult.discrepancyAmount;
                        discrepancyCurrency = matchResult.discrepancyCurrency;
                        dateDiff = matchResult.dateDiff;
                        matchedExternals.put(external, true);
                        bestMatch = null;
                        bestMatchExternal = null;
                        break;
                    } else if (bestMatch == null) {
                        // Record first mismatch as best match (for amount/currency/date mismatches)
                        bestMatch = matchResult;
                        bestMatchExternal = external;
                    }
                }
            }
            
            // If no exact match found but had a potential match with discrepancy, use that
            if (matchedExternal == null && bestMatch != null) {
                matchedExternal = bestMatchExternal;
                status = bestMatch.status;
                explanation = bestMatch.explanation;
                discrepancy = bestMatch.discrepancyAmount;
                discrepancyCurrency = bestMatch.discrepancyCurrency;
                dateDiff = bestMatch.dateDiff;
                matchedExternals.put(bestMatchExternal, true);
            }

            var result = new ReconciliationResult(accountId, internal.getId(), status, explanation);
            if (matchedExternal != null) {
                result.setExternalTransactionId(matchedExternal.getId());
            }
            if (discrepancy != null) {
                result.setDiscrepancyAmount(discrepancy);
            }
            if (discrepancyCurrency != null) {
                result.setDiscrepancyCurrency(discrepancyCurrency);
            }
            if (dateDiff != null) {
                result.setDateDifference(dateDiff);
            }
            reconciliationRepository.save(result);
        }

        for (var entry : matchedExternals.entrySet()) {
            if (!entry.getValue()) {
                var result = new ReconciliationResult(accountId, null, 
                    ReconciliationStatus.MISSING_INTERNAL, "No matching internal transaction");
                // Store external ref in explanation since we don't have internal transaction ID
                reconciliationRepository.save(result);
            }
        }
    }

    private void reconcileUnmatchedExternal(UUID accountId, List<ExternalTransaction> externals) {
        for (ExternalTransaction external : externals) {
            var result = new ReconciliationResult(accountId, null,
                ReconciliationStatus.MISSING_INTERNAL, "No matching internal transaction");
            result.setExternalTransactionId(external.getId());
            reconciliationRepository.save(result);
        }
    }

    private MatchResult compareTransactions(InternalTransaction internal, ExternalTransaction external) {
        if (!internal.getCurrencyCode().equals(external.getCurrencyCode())) {
            return new MatchResult(false, ReconciliationStatus.CURRENCY_MISMATCH,
                "Currency mismatch: " + internal.getCurrencyCode() + " vs " + external.getCurrencyCode());
        }

        BigDecimal difference = internal.getAmount().subtract(external.getAmount()).abs();
        if (difference.compareTo(amountTolerance) > 0) {
            return new MatchResult(false, ReconciliationStatus.AMOUNT_MISMATCH,
                "Amount mismatch: " + internal.getAmount() + " vs " + external.getAmount(),
                difference, external.getCurrencyCode());
        }

        int daysDiff = Math.abs((int) java.time.temporal.ChronoUnit.DAYS.between(
            internal.getPostingDate(), external.getPostingDate()));
        if (daysDiff > dateTolerance) {
            return new MatchResult(false, ReconciliationStatus.DATE_MISMATCH,
                "Date mismatch: " + internal.getPostingDate() + " vs " + external.getPostingDate(),
                null, null, external.getPostingDate().minusDays(daysDiff));
        }

        return new MatchResult(true, ReconciliationStatus.MATCHED, "Transactions matched successfully");
    }

    private static class AccountRef {
        UUID accountId;
        String ref;
        AccountRef(UUID accountId, String ref) {
            this.accountId = accountId;
            this.ref = ref;
        }
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof AccountRef ar)) return false;
            return accountId.equals(ar.accountId) && ref.equals(ar.ref);
        }
        @Override
        public int hashCode() {
            return Objects.hash(accountId, ref);
        }
    }

    private static class MatchResult {
        boolean matched;
        ReconciliationStatus status;
        String explanation;
        BigDecimal discrepancyAmount;
        String discrepancyCurrency;
        LocalDate dateDiff;

        MatchResult(boolean matched, ReconciliationStatus status, String explanation) {
            this.matched = matched;
            this.status = status;
            this.explanation = explanation;
        }

        MatchResult(boolean matched, ReconciliationStatus status, String explanation,
                   BigDecimal discrepancyAmount, String currency) {
            this(matched, status, explanation);
            this.discrepancyAmount = discrepancyAmount;
            this.discrepancyCurrency = currency;
        }

        MatchResult(boolean matched, ReconciliationStatus status, String explanation,
                   BigDecimal discrepancyAmount, String currency, LocalDate dateDiff) {
            this(matched, status, explanation, discrepancyAmount, currency);
            this.dateDiff = dateDiff;
        }
    }
}
