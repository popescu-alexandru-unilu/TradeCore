package dev.tradecore.matching;
import java.math.BigDecimal;
import java.util.*;
import dev.tradecore.domain.order.OrderStatus;
import dev.tradecore.domain.order.Order;
import dev.tradecore.domain.order.OrderSide;
import dev.tradecore.domain.trade.TradeExecution;
public class OrderBook{
    private final BruteForceMatcher matcher = new BruteForceMatcher();
    private final NavigableMap<BigDecimal, PriceLevel> bids = new TreeMap<>(Comparator.reverseOrder());//highest buy first
    private final NavigableMap<BigDecimal, PriceLevel> asks = new TreeMap<>();// lowest sell price first
    //TreeMap sorts prices, while Deque preserves time priority within a price level.
    private final Map<Long,OrderNode> index = new HashMap<>();

    public void add(Order order){
        if (order == null) throw new IllegalArgumentException("Order required");
        if(index.containsKey(order.getId()))throw new IllegalArgumentException("Duplicate order");
        NavigableMap<BigDecimal, PriceLevel> side = order.getSide() == OrderSide.BUY ? bids : asks;
        PriceLevel level = side.computeIfAbsent(order.getLimitPrice(), price -> new PriceLevel());
        OrderNode node = level.addLast(order);
        index.put(order.getId(),node);

    }
    public Order peekBestAsk(){
        if(asks.isEmpty())return null;
        return asks.firstEntry().getValue().peekFirst().order;
    }
     public Order peekBestBids(){
        if(bids.isEmpty())return null;
        return bids.firstEntry().getValue().peekFirst().order;
    }
    public void removeBestBids(){
        if(bids.isEmpty()) return;
        Map.Entry<BigDecimal,PriceLevel> entry = bids.firstEntry();
        PriceLevel level = entry.getValue();
         OrderNode removed = level.pollFirst();
         index.remove(removed.order.getId());
        if(level.isEmpty()){
            bids.remove(entry.getKey());
        }

    }
     public void removeBestAsk(){
        if(asks.isEmpty()) return;
        Map.Entry<BigDecimal,PriceLevel> entry = asks.firstEntry();
        PriceLevel level = entry.getValue();
         OrderNode removed = level.pollFirst();
         index.remove(removed.order.getId());
        if(level.isEmpty()){
            asks.remove(entry.getKey());
        }

    }
    public List<TradeExecution> processBuy(Order buy){
        List<TradeExecution> executions = new ArrayList<>();
        while (buy.getRemainingQuantity().signum() > 0 ){
           Order seller = peekBestAsk();
           if(seller == null)break;
            if(buy.getLimitPrice().compareTo(seller.getLimitPrice()) < 0)break;
         
          executions.add(matcher.executeMatch(buy,seller,seller.getLimitPrice()));
          
           if(seller.getStatus() == OrderStatus.FILLED)removeBestAsk();
        }
        if(buy.getRemainingQuantity().signum() > 0){
            add(buy);
            }
        return List.copyOf(executions);
    }
    public List<TradeExecution> processSell(Order sell){
        List<TradeExecution> executions = new ArrayList<>();

        while (sell.getRemainingQuantity().signum() > 0 ){
           Order buyer = peekBestBids();
           if(buyer == null)break;
            if(sell.getLimitPrice().compareTo(buyer.getLimitPrice()) > 0)break;
         
           executions.add(matcher.executeMatch(buyer,sell,buyer.getLimitPrice()));
           
           if(buyer.getStatus() == OrderStatus.FILLED)removeBestBids();
        }
        if(sell.getRemainingQuantity().signum() > 0){
            add(sell);
            }
        return List.copyOf(executions);
    }
    public boolean cancelOrder(Long orderId){
         OrderNode node = index.get(orderId);
         if (node == null)return false;
         PriceLevel level = node.level;
         node.order.cancel();
         level.unlink(node);
         index.remove(orderId);
         if (level.isEmpty()){ 
            if(node.order.getSide() == OrderSide.BUY){
             bids.remove(node.order.getLimitPrice());
         }else{
            asks.remove(node.order.getLimitPrice());
         }
         }
         return true;

    }

}