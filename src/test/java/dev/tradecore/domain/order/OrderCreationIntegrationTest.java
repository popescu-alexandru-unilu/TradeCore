package dev.tradecore.service;
import java.math.BigDecimal;

import dev.tradecore.domain.order.OrderSide;
import dev.tradecore.service.order.CreateOrderCommand;
import dev.tradecore.domain.order.Order;
import dev.tradecore.domain.order.OrderStatus;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.api.Assertions.*;
import dev.tradecore.persistence.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
@Testcontainers
@SpringBootTest
public class OrderCreationIntegrationTest{
    @Autowired
    private OrderRepository repoOrd;
    @Autowired
    private OrderService orderService;
    @Autowired
    private JdbcTemplate jdbc;

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");
    @Test 
    void shouldCreateBuyOrderAndReserveFunds() {
    // 1. Insert account with 1000 balance
    Long accId = jdbc.queryForObject("""
    INSERT INTO accounts(balance,reserved) VALUES(?,?)
    RETURNING id
    """,Long.class,BigDecimal.valueOf(1000),BigDecimal.ZERO);
    Long instrumentId = jdbc.queryForObject(""" 
    INSERT INTO instruments(symbol,name) VALUES(?,?)
    RETURNING id
    """, Long.class,"TESTCREATIONORDER", "InstrumentIDTEST");
    CreateOrderCommand command = new CreateOrderCommand(accId,instrumentId,OrderSide.BUY,BigDecimal.TEN,BigDecimal.valueOf(20));
   Long orderId = orderService.createOrder(command);
    assertNotNull(orderId);
   Order order= repoOrd.findById(orderId).orElseThrow();
  
   assertEquals(OrderStatus.PENDING,order.getStatus());
   
    BigDecimal reserved = jdbc.queryForObject("""
SELECT reserved FROM accounts WHERE id = ?
""", BigDecimal.class,accId);
assertEquals(0,reserved.compareTo(BigDecimal.valueOf(200)));
    

    // 2. Insert instrument

    // 3. CreateOrderCommand: BUY 10 at 20

    // 4. Call orderService.createOrder(command)

    // 5. Verify the generated order ID

    // 6. Verify reserved = 200

    // 7. Verify the saved order is PENDING


}
@Test
void shouldRoundCashReservationUpwards(){
     Long accId = jdbc.queryForObject("""
    INSERT INTO accounts(balance,reserved) VALUES(?,?)
    RETURNING id
    """,Long.class,BigDecimal.valueOf(1000),BigDecimal.ZERO);
    Long instrumentId = jdbc.queryForObject(""" 
    INSERT INTO instruments(symbol,name) VALUES(?,?)
    RETURNING id
    """, Long.class,"TESTROUNDING", "RoundingTest");
    CreateOrderCommand command = new CreateOrderCommand(  accId,
        instrumentId,
        OrderSide.BUY,
        new BigDecimal("0.3333"),
        new BigDecimal("0.3333"));
   Long orderId = orderService.createOrder(command);
    BigDecimal reserved = jdbc.queryForObject("""
SELECT reserved FROM accounts WHERE id = ?
""", BigDecimal.class,accId);
assertEquals(0,reserved.compareTo(new BigDecimal("0.1111")));
}
}