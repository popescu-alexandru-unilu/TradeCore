package dev.tradecore.matching;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import dev.tradecore.domain.order.Order;
import dev.tradecore.domain.order.OrderStatus;
import java.util.List;
import dev.tradecore.domain.trade.TradeExecution;
import dev.tradecore.domain.order.OrderSide;

public class MatchingEngineTest{
@Test
void shouldNotMatchOrdersAcrossDifferentInstruments(){
    MatchingEngine engine = new MatchingEngine();
    Order buyerA = Order.createOrder(2L,20L,2L,OrderSide.BUY, BigDecimal.TEN, BigDecimal.valueOf(100));
   Order sellerA = Order.createOrder(1L, 10L,1L,OrderSide.SELL,BigDecimal.TEN, BigDecimal.valueOf(100));
  
  
  List<TradeExecution> executed1 = engine.processOrder(buyerA);
List<TradeExecution> executed2 = engine.processOrder(sellerA);

assertTrue(executed1.isEmpty());
assertTrue(executed2.isEmpty());


assertEquals(OrderStatus.PENDING, sellerA.getStatus());
assertEquals(OrderStatus.PENDING, buyerA.getStatus());
}
}