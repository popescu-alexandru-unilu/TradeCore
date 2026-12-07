package dev.tradecore.api.order;
import java.math.BigDecimal;
import dev.tradecore.domain.order.OrderSide;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotNull;
import dev.tradecore.service.order.CreateOrderCommand;
public record CreateOrderRequest(
    @Positive
    @NotNull
    Long accountId,
    @Positive
    @NotNull
    Long instrumentId,
    @NotNull
    OrderSide side,
    @Positive
    @NotNull
    BigDecimal quantity,
    @Positive
    @NotNull
    BigDecimal limitPrice){
 public CreateOrderCommand toCommand(){
    return new CreateOrderCommand( accountId,
        instrumentId,
        side,
        quantity,
        limitPrice);
 } 
}

