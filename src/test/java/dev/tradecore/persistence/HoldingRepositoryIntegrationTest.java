package dev.tradecore.persistence;

import dev.tradecore.persistence.HoldingRepository;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import java.math.BigDecimal;

@SpringBootTest
@Testcontainers
public class HoldingRepositoryIntegrationTest {
 @Autowired
 private JdbcTemplate jdbc;
 @Autowired
 private HoldingRepository holdRepo;
 @Container
 @ServiceConnection
 static PostgreSQLContainer psotgres =  new PostgreSQLContainer("postgres:17");
 @Test
 void shouldCompleteHoldingsLifecycle(){
// to do tests
Long instrumentId = jdbc.queryForObject("""
            INSERT INTO instruments(symbol, name)
            VALUES (?, ?)
            RETURNING id
            """, Long.class, "TEST_PERSISTENCE", "Test Instrument"); 
Long accId = jdbc.queryForObject("""
INSERT INTO accounts(balance,reserved) VALUES(?, ?)
RETURNING id 
""",Long.class,BigDecimal.valueOf(100),BigDecimal.valueOf(25));
 jdbc.update("""
INSERT INTO account_holdings
(account_id,instrument_id,quantity,reserved)
VALUES(?,?,?,?)
""",accId,instrumentId,BigDecimal.valueOf(100),BigDecimal.ZERO );
boolean success = holdRepo.reserve(accId,instrumentId, BigDecimal.valueOf(40));
assertTrue(success);
BigDecimal availableQuantity = jdbc.queryForObject("""
SELECT quantity - reserved
FROM account_holdings
WHERE account_id = ? AND instrument_id = ?
""",BigDecimal.class, accId,instrumentId);
 assertEquals(0,BigDecimal.valueOf(60).compareTo(availableQuantity));
 boolean success2 = holdRepo.release(accId,instrumentId,BigDecimal.valueOf(10));
assertTrue(success2);
BigDecimal availableQuantityAfterRelease = jdbc.queryForObject("""
SELECT quantity - reserved
FROM account_holdings
WHERE account_id = ? AND instrument_id = ?
""",BigDecimal.class, accId,instrumentId);
 assertEquals(0,BigDecimal.valueOf(70).compareTo(availableQuantityAfterRelease));
 }

 @Test
 void shouldRejectInsufficientHoldings(){
    Long instrumentId = jdbc.queryForObject("""
            INSERT INTO instruments(symbol, name)
            VALUES (?, ?)
            RETURNING id
            """, Long.class, "TEST_HOLDINGS", "Test Instruments"); 
Long accId = jdbc.queryForObject("""
INSERT INTO accounts(balance,reserved) VALUES(?, ?)
RETURNING id 
""",Long.class,BigDecimal.valueOf(100),BigDecimal.valueOf(25));

jdbc.update("""
INSERT INTO account_holdings
(account_id,instrument_id,quantity,reserved)
VALUES(?,?,?,?)
""",accId,instrumentId,BigDecimal.valueOf(100),BigDecimal.valueOf(80) );
boolean success = holdRepo.reserve(accId,instrumentId,BigDecimal.valueOf(30));
assertFalse(success);
BigDecimal availableQuantity = jdbc.queryForObject("""
SELECT quantity - reserved
FROM account_holdings
WHERE account_id = ? AND instrument_id = ?
""",BigDecimal.class, accId,instrumentId);
assertEquals(0,BigDecimal.valueOf(20).compareTo(availableQuantity));

 }

}