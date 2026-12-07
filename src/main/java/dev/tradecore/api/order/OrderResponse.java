package dev.tradecore.api.order;
import java.math.BigDecimal;
import dev.tradecore.domain.order.Order;
import dev.tradecore.domain.order.OrderStatus;
import dev.tradecore.domain.order.OrderSide;
public record  OrderResponse(
Long id,
Long accountId,
Long instrumentId,
OrderSide side,
OrderStatus status,
BigDecimal quantity,
BigDecimal filledQuantity,
BigDecimal limitPrice
){
    public static OrderResponse fromOrder(Order order){
       return new OrderResponse(order.getId(),order.getAccountId(),order.getInstrumentId(),order.getSide(),order.getStatus(),order.getQuantity(),order.getFilledQuantity(),order.getLimitPrice());
    }
}

