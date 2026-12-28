package dev.tradecore.service;

import dev.tradecore.domain.order.OrderSide;
import dev.tradecore.persistence.AccountRepository;
import dev.tradecore.persistence.InstrumentRepository;
import dev.tradecore.persistence.OrderRepository;
import dev.tradecore.service.order.CreateOrderCommand;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class OrderServiceValidationTest {
    private final AccountRepository accounts = mock(AccountRepository.class);
    private final InstrumentRepository instruments = mock(InstrumentRepository.class);
    private final OrderRepository orders = mock(OrderRepository.class);
    private final OrderService service = new OrderService(accounts, instruments, orders);

    @Test
    void shouldRejectNullQuantityBeforeRepositoryAccess() {
        CreateOrderCommand command = new CreateOrderCommand(
            1L, 2L, OrderSide.BUY, null, BigDecimal.TEN);

        assertThrows(IllegalArgumentException.class, () -> service.createOrder(command));
        verifyNoInteractions(accounts, instruments, orders);
    }

    @Test
    void shouldRejectNullLimitPriceBeforeRepositoryAccess() {
        CreateOrderCommand command = new CreateOrderCommand(
            1L, 2L, OrderSide.BUY, BigDecimal.TEN, null);

        assertThrows(IllegalArgumentException.class, () -> service.createOrder(command));
        verifyNoInteractions(accounts, instruments, orders);
    }
}
