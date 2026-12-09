package com.ledgerflow.batch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class TransactionParserTest {
    private final TransactionParser parser = new TransactionParser();
    private static final String ID = "a0b7ad88-bc3a-42e5-ac83-a130f87148f4";

    @Test
    void parsesMoneyExactlyAndQuotedAccount() {
        var result = parser.parse(ID + ",\"account,one\",2024-01-02,-12.30,USD");
        assertEquals("account,one", result.accountId());
        assertEquals(new BigDecimal("-12.30"), result.amount());
    }

    @Test
    void rejectsMalformedRecordsWithoutRounding() {
        for (String line : new String[] {
                "bad,account,2024-01-02,1.00,USD",
                ID + ",account,not-a-date,1.00,USD",
                ID + ",account,2024-01-02,1.001,USD",
                ID + ",account,2024-01-02,100000000000000000.00,USD",
                ID + ",account,2024-01-02,1.00,usd",
                ID + ",,2024-01-02,1.00,USD",
                ID + ",account,2024-01-02,1.00",
                ID + ",account,2024-01-02,1.00,USD,extra"
        }) {
            assertThrows(InvalidTransactionException.class, () -> parser.parse(line), line);
        }
    }
}
