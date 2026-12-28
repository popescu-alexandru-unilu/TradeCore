package dev.tradecore.domain.trade;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;

import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.NullSource;
import static org.junit.jupiter.api.Assertions.*;
public class TradeExecutionTest{
@Test
void shouldCreateValidTradeExecution(){
     TradeExecution trade = new TradeExecution(1L,
    10L,
    20L,
    BigDecimal.valueOf(5),
    BigDecimal.valueOf(200),
    Instant.parse("2026-11-23T10:00:00Z"));
    assertNotNull(trade);
}

@ParameterizedTest
@NullSource 
@ValueSource(longs ={0L,-1L})
void shouldRejectInvalidIds(Long invalidId){
    assertThrows(IllegalArgumentException.class,()-> new TradeExecution( invalidId,
            2L,
            3L,
            BigDecimal.ONE,
            BigDecimal.TEN,
            Instant.now()));
}

@ParameterizedTest
@NullSource
@ValueSource(strings = {"0","-1"})
void shouldRejectInvalidAmounts(BigDecimal invalidAmount){
assertThrows(IllegalArgumentException.class, ()-> new TradeExecution(1L,2L,3L,invalidAmount,BigDecimal.TEN,Instant.now()));
}
@Test
void shouldRejectNullExecutionTime(){
assertThrows(IllegalArgumentException.class, ()-> new TradeExecution(1L,2L,3L,BigDecimal.ONE,BigDecimal.TEN,null));
}
}