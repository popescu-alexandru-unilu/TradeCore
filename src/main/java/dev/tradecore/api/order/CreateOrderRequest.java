package dev.tradecore.api.order;
import java.math.BigDecimal;
import dev.tradecore.domain.order.OrderSide;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotNull;
import dev.tradecore.service.order.CreateOrderCommand;
import jakarta.validation.constraints.Digits;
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
    @Digits(integer = 15 , fraction = 4)
    BigDecimal quantity,
    @Positive
    @NotNull
    @Digits(integer =15 , fraction = 4)
    BigDecimal limitPrice){
 public CreateOrderCommand toCommand(){
    return new CreateOrderCommand( accountId,
        instrumentId,
        side,
        quantity,
        limitPrice);
 } 
}

