package dev.tradecore.domain.trade;

import static org.junit.jupiter.api.Assertions.*;
import dev.tradecore.persistence.TradeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import java.math.BigDecimal;
import java.util.Map;
import java.time.Instant;
import dev.tradecore.domain.order.OrderSide;
@SpringBootTest
@Testcontainers
public class TradeRepositoryIntegrationTest{
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");
  
    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
private TradeRepository tradeRepository;
    
@Test
void shouldPersistTradeExecution(){

        Long buyerId = jdbc.queryForObject("""
            INSERT INTO accounts(balance, reserved)
            VALUES (?, ?)
            RETURNING id
            """, Long.class,
            BigDecimal.valueOf(10000), BigDecimal.ZERO);

        Long sellerId = jdbc.queryForObject("""
            INSERT INTO accounts(balance, reserved)
            VALUES (?, ?)
            RETURNING id
            """, Long.class,
            BigDecimal.valueOf(1500), BigDecimal.ZERO);

        Long instrumentId = jdbc.queryForObject("""
            INSERT INTO instruments(symbol, name)
            VALUES (?, ?)
            RETURNING id
            """, Long.class, "TEST_PERSISTENCE", "Test Instrument");

        Long buyOrderId = jdbc.queryForObject("""
            INSERT INTO orders(account_id, instrument_id, side, quantity, limit_price)
            VALUES (?, ?, ?, ?, ?)
            RETURNING id
            """, Long.class,
            buyerId, instrumentId, OrderSide.BUY.name(),
            BigDecimal.valueOf(15), BigDecimal.valueOf(600));

        Long sellOrderId = jdbc.queryForObject("""
            INSERT INTO orders(account_id, instrument_id, side, quantity, limit_price)
            VALUES (?, ?, ?, ?, ?)
            RETURNING id
            """, Long.class,
            sellerId, instrumentId, OrderSide.SELL.name(),
            BigDecimal.valueOf(20), BigDecimal.valueOf(550));

        TradeExecution execution = new TradeExecution(
            buyOrderId,
            sellOrderId,
            instrumentId,
            BigDecimal.valueOf(15),
            BigDecimal.valueOf(575),
            Instant.now()
        );

        Trade saved = tradeRepository.save(execution);

        assertNotNull(saved);

        Map<String, Object> row = jdbc.queryForMap("""
            SELECT buy_order_id, sell_order_id, quantity,
                   execution_price, executed_at
            FROM trades
            WHERE buy_order_id = ? AND sell_order_id = ?
            """, buyOrderId, sellOrderId);

        assertEquals(buyOrderId,
            ((Number) row.get("buy_order_id")).longValue());

        assertEquals(sellOrderId,
            ((Number) row.get("sell_order_id")).longValue());

        assertEquals(0,
            new BigDecimal(row.get("quantity").toString())
                .compareTo(BigDecimal.valueOf(15)));

        assertEquals(0,
            new BigDecimal(row.get("execution_price").toString())
                .compareTo(BigDecimal.valueOf(575)));
    }
 @Test
    void shouldRejectCrossInstrumentTrade() {

        Long buyerId = jdbc.queryForObject("""
            INSERT INTO accounts(balance, reserved)
            VALUES (?, ?)
            RETURNING id
            """, Long.class,
            BigDecimal.valueOf(10000), BigDecimal.ZERO);

        Long sellerId = jdbc.queryForObject("""
            INSERT INTO accounts(balance, reserved)
            VALUES (?, ?)
            RETURNING id
            """, Long.class,
            BigDecimal.valueOf(1500), BigDecimal.ZERO);

        Long instrumentA = jdbc.queryForObject("""
            INSERT INTO instruments(symbol, name)
            VALUES (?, ?)
            RETURNING id
            """, Long.class, "TEST_A", "Instrument A");

        Long instrumentB = jdbc.queryForObject("""
            INSERT INTO instruments(symbol, name)
            VALUES (?, ?)
            RETURNING id
            """, Long.class, "TEST_B", "Instrument B");

        Long buyOrderId = jdbc.queryForObject("""
            INSERT INTO orders(account_id, instrument_id, side, quantity, limit_price)
            VALUES (?, ?, ?, ?, ?)
            RETURNING id
            """, Long.class,
            buyerId, instrumentA, OrderSide.BUY.name(),
            BigDecimal.valueOf(10), BigDecimal.valueOf(600));

        Long sellOrderId = jdbc.queryForObject("""
            INSERT INTO orders(account_id, instrument_id, side, quantity, limit_price)
            VALUES (?, ?, ?, ?, ?)
            RETURNING id
            """, Long.class,
            sellerId, instrumentB, OrderSide.SELL.name(),
            BigDecimal.valueOf(10), BigDecimal.valueOf(550));

        TradeExecution execution = new TradeExecution(
            buyOrderId,
            sellOrderId,
            instrumentA,
            BigDecimal.valueOf(10),
            BigDecimal.valueOf(575),
            Instant.now()
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> tradeRepository.save(execution)
        );

        Integer count = jdbc.queryForObject("""
            SELECT COUNT(*)
            FROM trades
            WHERE buy_order_id = ? AND sell_order_id = ?
            """, Integer.class, buyOrderId, sellOrderId);

        assertEquals(0, count);
    }


    @Test
    void shouldRejectExecutionDeclaringDifferentInstrument() {
        Long buyerId = jdbc.queryForObject("""
            INSERT INTO accounts(balance, reserved)
            VALUES (?, ?) RETURNING id
            """, Long.class, BigDecimal.valueOf(10000), BigDecimal.ZERO);
        Long sellerId = jdbc.queryForObject("""
            INSERT INTO accounts(balance, reserved)
            VALUES (?, ?) RETURNING id
            """, Long.class, BigDecimal.valueOf(1500), BigDecimal.ZERO);
        Long actualInstrumentId = jdbc.queryForObject("""
            INSERT INTO instruments(symbol, name)
            VALUES (?, ?) RETURNING id
            """, Long.class, "TEST_DECLARED_A", "Actual Instrument");
        Long declaredInstrumentId = jdbc.queryForObject("""
            INSERT INTO instruments(symbol, name)
            VALUES (?, ?) RETURNING id
            """, Long.class, "TEST_DECLARED_B", "Wrong Instrument");

        Long buyOrderId = jdbc.queryForObject("""
            INSERT INTO orders(account_id, instrument_id, side, quantity, limit_price)
            VALUES (?, ?, ?, ?, ?) RETURNING id
            """, Long.class, buyerId, actualInstrumentId, OrderSide.BUY.name(),
            BigDecimal.TEN, BigDecimal.valueOf(600));
        Long sellOrderId = jdbc.queryForObject("""
            INSERT INTO orders(account_id, instrument_id, side, quantity, limit_price)
            VALUES (?, ?, ?, ?, ?) RETURNING id
            """, Long.class, sellerId, actualInstrumentId, OrderSide.SELL.name(),
            BigDecimal.TEN, BigDecimal.valueOf(550));

        TradeExecution execution = new TradeExecution(
            buyOrderId, sellOrderId, declaredInstrumentId,
            BigDecimal.TEN, BigDecimal.valueOf(575), Instant.now());

        assertThrows(IllegalArgumentException.class, () -> tradeRepository.save(execution));

        Integer count = jdbc.queryForObject("""
            SELECT COUNT(*) FROM trades
            WHERE buy_order_id = ? AND sell_order_id = ?
            """, Integer.class, buyOrderId, sellOrderId);
        assertEquals(0, count);
    }
}
