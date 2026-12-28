package dev.tradecore.domain.account;
import java.math.BigDecimal;
public record AccountHolding(
    Long accountId,
    Long instrumentId,
    BigDecimal quantity,
    BigDecimal reserved
) {public BigDecimal availableQuantity() {
    return quantity.subtract(reserved);
}}