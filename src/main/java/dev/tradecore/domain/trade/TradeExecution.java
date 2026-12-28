package dev.tradecore.domain.trade;
import java.math.BigDecimal;
import java.time.Instant;
public record TradeExecution( Long buyOrderId,
    Long sellOrderId,
    Long instrumentId,
    BigDecimal quantity,
    BigDecimal executionPrice,
    Instant executedAt){
        public TradeExecution{
           if(sellOrderId == null || sellOrderId <= 0 )throw new IllegalArgumentException("Invalid order id");
           if(buyOrderId == null || buyOrderId <= 0)throw new IllegalArgumentException("Invalid order id");
           if(instrumentId == null || instrumentId <= 0) throw new IllegalArgumentException("Invalid instrument id");
           if(quantity == null || quantity.signum() <= 0)throw new IllegalArgumentException("The quantity must be positive");
           if(executionPrice == null || executionPrice.signum() <= 0) throw new IllegalArgumentException("The executionPrice must be positive");
           if(executedAt == null) throw  new  IllegalArgumentException("Wrong execution time of the order");
           if(sellOrderId.equals(buyOrderId))throw new IllegalArgumentException("The sell order must be  different from the buy order ");
        }
  
}