package dev.tradecore.matching;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import dev.tradecore.domain.order.Order;
import dev.tradecore.domain.order.OrderStatus;
import dev.tradecore.domain.order.OrderFixture;
import java.util.List;
import dev.tradecore.domain.trade.TradeExecution;
public class OrderBookTest{
@Test
void shouldRespectFIFOAndPartialFills(){
    OrderBook book = new OrderBook();
    Order sellerA  = OrderFixture.sellOrder(  2L, BigDecimal.valueOf(3), BigDecimal.valueOf(100));
    Order sellerB = OrderFixture.sellOrder(3L, BigDecimal.valueOf(5), BigDecimal.valueOf(100));
    book.add(sellerA);
    book.add(sellerB);
    Order buy = OrderFixture.buyOrder(BigDecimal.valueOf(6));
   List<TradeExecution> executions = book.processBuy(buy);
   assertEquals(2, executions.size());

assertEquals(0, executions.get(0).quantity()
    .compareTo(BigDecimal.valueOf(3)));

assertEquals(0, executions.get(1).quantity()
    .compareTo(BigDecimal.valueOf(3)));
    assertEquals(OrderStatus.FILLED, sellerA.getStatus());
    assertEquals(OrderStatus.PARTIALLY_FILLED, sellerB.getStatus());
    assertEquals(0,sellerB.getRemainingQuantity().compareTo(BigDecimal.valueOf(2)));
    assertEquals(sellerB,book.peekBestAsk());

}
@Test
void shouldCancelMiddleOrderAndPreserveFIFO() {
    OrderBook book = new OrderBook();
    Order sellerA = OrderFixture.sellOrder(1L, BigDecimal.valueOf(5), BigDecimal.valueOf(100));
    Order sellerB = OrderFixture.sellOrder(2L, BigDecimal.valueOf(5), BigDecimal.valueOf(100));
     Order sellerC = OrderFixture.sellOrder(3L, BigDecimal.valueOf(5), BigDecimal.valueOf(100));
     book.add(sellerA);
    book.add(sellerB);
    book.add(sellerC);
    assertTrue(book.cancelOrder(sellerB.getId()));
    assertEquals(OrderStatus.CANCELLED, sellerB.getStatus());
    assertSame(sellerA,book.peekBestAsk());
    book.removeBestAsk();
    assertSame(sellerC,book.peekBestAsk());
    assertFalse(book.cancelOrder(sellerB.getId()));

    // Add three sell orders at the same price.
    // Cancel the second order.
    // Verify its status is CANCELLED.
    // Verify the first order remains at the front.
    // Remove the first order.
    // Verify the third order is now at the front.
}
}