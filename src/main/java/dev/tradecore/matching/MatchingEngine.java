package dev.tradecore.matching;
import java.math.BigDecimal;
import java.util.*;
import dev.tradecore.domain.trade.TradeExecution;
import dev.tradecore.domain.order.Order;
import dev.tradecore.domain.order.OrderSide;
public class MatchingEngine{
    private final Map<Long,OrderBook> books = new HashMap<>();

 public List<TradeExecution> processOrder(Order order){
  
if(order == null)throw new IllegalArgumentException("The order is required");

OrderBook book = books.computeIfAbsent(order.getInstrumentId(), id -> new OrderBook());
if(OrderSide.BUY == order.getSide()){
   return  book.processBuy(order);
}else {
   return  book.processSell(order);
}

 }
 public boolean cancelOrder(Long orderId,Long instrumentId){
    OrderBook book = books.get(instrumentId);
    if(book == null)return false;
    return book.cancelOrder(orderId);
 }
}