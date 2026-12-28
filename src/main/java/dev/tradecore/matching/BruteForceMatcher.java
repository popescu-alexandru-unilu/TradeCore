package dev.tradecore.matching;
import dev.tradecore.domain.order.Order;
import dev.tradecore.domain.order.OrderSide;
import java.util.List;
import java.math.BigDecimal;
import dev.tradecore.domain.trade.TradeExecution;
import java.time.Instant;
import java.util.ArrayList;
import dev.tradecore.domain.order.OrderStatus;
 public class BruteForceMatcher{
     public boolean canMatch(Order buy, Order sell){
        if(buy == null || sell == null)return false;
        if(buy.getStatus() == OrderStatus.CANCELLED || sell.getStatus() == OrderStatus.CANCELLED){return false;}
        if((buy.getRemainingQuantity().signum() > 0) && (sell.getRemainingQuantity().signum() > 0)&&(buy.getLimitPrice().compareTo(sell.getLimitPrice())>= 0)  && (buy.getInstrumentId().equals(sell.getInstrumentId())) && (buy.getSide()== OrderSide.BUY) && (sell.getSide()== OrderSide.SELL)){
            return true;
        }
        return false;
     }
     public TradeExecution executeMatch(Order buy, Order sell,BigDecimal executionPrice){
        if(!canMatch(buy,sell))throw new IllegalArgumentException("Orders cannot match");
        if(executionPrice == null || (executionPrice.compareTo(buy.getLimitPrice()) > 0) || (executionPrice.compareTo(sell.getLimitPrice()) < 0 ))throw new IllegalArgumentException("The order executionPrice must be between both limit prices");
        BigDecimal executedShares = buy.getRemainingQuantity().min(sell.getRemainingQuantity());
      TradeExecution execution = new TradeExecution(buy.getId(),sell.getId(),buy.getInstrumentId(),executedShares,executionPrice,Instant.now());

        buy.applyFill(executedShares);
        sell.applyFill(executedShares);
        return execution;
     }
     public List<TradeExecution> matchBuy(Order buy, List<Order> sellOrders){
        List<TradeExecution> executions = new ArrayList<>();
    while(buy.getRemainingQuantity().signum() > 0){
        Order best = findBestSell(buy,sellOrders);
        if(best == null )break;
            executions.add(executeMatch(buy,best,best.getLimitPrice()));
             
       
        
        
    }
    return List.copyOf(executions);
     }
      public List<TradeExecution> matchSell(Order sell, List<Order> buyOrders){
        List<TradeExecution> executions = new ArrayList<>();
    while(sell.getRemainingQuantity().signum() > 0){
        Order best = findBestBuy(sell,buyOrders);
        if(best == null )break;
            executions.add( executeMatch(best,sell,best.getLimitPrice()));
             
       
        
        
    }
    
    return List.copyOf(executions);
     }
     public Order findBestSell(Order buy, List<Order>sellOrders){
           Order best = null;
           for (Order sell : sellOrders){
            if(!canMatch(buy,sell))continue;
           
            if (best == null || sell.getLimitPrice().compareTo(best.getLimitPrice()) < 0 ){
                best = sell;
            }
           }
           return best;
     }
     public Order findBestBuy(Order sell, List<Order>buyOrders){
        Order best = null;
        for (Order buy : buyOrders){
            if(!canMatch(buy,sell))continue;
            if(buy == null || buy.getLimitPrice().compareTo(best.getLimitPrice()) > 0){best=buy;}
        }
        return best;
     }
 }