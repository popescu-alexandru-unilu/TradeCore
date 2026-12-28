package dev.tradecore.service;

import java.math.BigDecimal;
import dev.tradecore.domain.order.Order;
import dev.tradecore.exception.OrderNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.RoundingMode;
import dev.tradecore.persistence.AccountRepository;
import dev.tradecore.persistence.InstrumentRepository;
import dev.tradecore.persistence.OrderRepository;

import dev.tradecore.domain.order.OrderSide;
import dev.tradecore.service.order.CreateOrderCommand;

import dev.tradecore.exception.AccountNotFoundException;
import dev.tradecore.exception.InstrumentNotFoundException;

@Service
public class OrderService{
    private final AccountRepository repoAcc;
    private final InstrumentRepository repoInstr;
    private final OrderRepository repoOrd;
    public OrderService(AccountRepository repoAcc, InstrumentRepository repoInstr, OrderRepository repoOrd){
        this.repoAcc = repoAcc;
        this.repoInstr = repoInstr;
        this.repoOrd = repoOrd;
    }
    @Transactional
    public Long createOrder(CreateOrderCommand command){
         if(command == null)throw new IllegalArgumentException("Order command is required");
       
        validateIds(command.accountId());
        validateIds(command.instrumentId());
        
        if(command.quantity() == null || command.quantity().signum() <= 0 )throw new IllegalArgumentException("Invalid quantity");
       
        if(command.limitPrice() == null || command.limitPrice().signum() <= 0 ) throw new IllegalArgumentException("Invalid limitPrice");
          validatePrecision(command.quantity(), "quantity");
        validatePrecision(command.limitPrice(), "limitPrice");
        if(command.side()== null  ){throw new IllegalArgumentException("Invalid order side");}
        if(!repoAcc.existsById(command.accountId())){
            throw new AccountNotFoundException(command.accountId());
        }
         if(!repoInstr.existsById(command.instrumentId())){
            throw new InstrumentNotFoundException(command.instrumentId());
        }
        if(command.side() == OrderSide.SELL){throw new IllegalArgumentException("SELL orders are not supported");}
       
            BigDecimal requireFunds = command.quantity().multiply(command.limitPrice()).setScale(4, RoundingMode.CEILING);
            boolean reserved = repoAcc.reserveFunds(command.accountId(),requireFunds);
            if(!reserved)throw new IllegalArgumentException("Insufficient funds");
        
        return repoOrd.save(command.accountId(),command.instrumentId(), command.side(), command.quantity(),command.limitPrice());

    }
    private static void validateIds(Long id){
      if(id == null || id <= 0)throw new IllegalArgumentException(" Invalid id");
 } 
  // 1. Validate orderId

    // 2. Call repoOrd.findById(orderId)

    // 3. If missing, throw OrderNotFoundException

    // 4. Otherwise return the Order
    public Order getOrderById(Long orderId){
     return repoOrd.findById(orderId).orElseThrow(()-> new OrderNotFoundException(orderId) );
    }  
private static void validatePrecision(BigDecimal value, String field) {
    if (value.scale() > 4 ||
        value.precision() - value.scale() > 15) {
        throw new IllegalArgumentException(
            field + " exceeds NUMERIC(19,4) precision"
        );
    }
}

    
}