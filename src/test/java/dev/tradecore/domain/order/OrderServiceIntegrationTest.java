package dev.tradecore.service;
import java.math.BigDecimal;

import dev.tradecore.domain.order.OrderSide;
import dev.tradecore.service.order.CreateOrderCommand;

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
 @SpringBootTest
 @Testcontainers
 public class OrderServiceIntegrationTest{
   
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");
@MockitoBean
 private  OrderRepository repoOrd;
 @Autowired
 private  JdbcTemplate jdbc;
 @Autowired
 private OrderService orderService;
@Test
void shouldRollbackReservationWhenOrderSaveFails(){
    Long accId = jdbc.queryForObject("""
INSERT INTO accounts(balance,reserved) VALUES(?, ?)
RETURNING id 
""",Long.class,BigDecimal.valueOf(1000),BigDecimal.ZERO);
Long instrumentId = jdbc.queryForObject("""
INSERT INTO instruments(symbol,name) VALUES(?, ?)
RETURNING id
""", Long.class, "TESTROLLBACK","Test Instrument");
when(repoOrd.save(anyLong(),anyLong(),eq(OrderSide.BUY),any(BigDecimal.class),any(BigDecimal.class))).thenThrow(new RuntimeException("Simulated db failure"));
CreateOrderCommand command = new CreateOrderCommand(accId, instrumentId, OrderSide.BUY, BigDecimal.TEN,BigDecimal.valueOf(20));
 RuntimeException ex  = assertThrows(RuntimeException.class,()->orderService.createOrder(command));
 assertEquals("Simulated db failure",ex.getMessage());

BigDecimal reserved = jdbc.queryForObject("""
SELECT reserved FROM accounts WHERE id = ?
""", BigDecimal.class,accId);
assertEquals(0,reserved.compareTo(BigDecimal.ZERO));
}


 }