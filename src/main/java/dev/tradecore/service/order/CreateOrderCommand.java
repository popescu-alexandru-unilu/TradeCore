package dev.tradecore.service.order;
import java.math.BigDecimal;
import dev.tradecore.domain.order.OrderSide;

public record CreateOrderCommand(
    Long accountId,
    Long instrumentId,
    OrderSide side,
    BigDecimal quantity,
    BigDecimal limitPrice){}