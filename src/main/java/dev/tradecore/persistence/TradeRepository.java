package dev.tradecore.persistence;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import dev.tradecore.domain.trade.TradeExecution;
import dev.tradecore.domain.trade.Trade;
import java.sql.Timestamp;
import org.springframework.dao.EmptyResultDataAccessException;
@Repository
public class TradeRepository{
private final JdbcTemplate jdbc;
public TradeRepository(JdbcTemplate jdbc){
    this.jdbc = jdbc;
}
public Trade save (TradeExecution execution){
    String sql = """ 
    INSERT INTO trades(buy_order_id,sell_order_id,quantity,execution_price,executed_at)
    SELECT b.id,
    s.id,
    ?,
    ?,
    ?
    FROM orders b
    JOIN orders s
    ON b.instrument_id = s.instrument_id
    WHERE b.id =?
    AND s.id = ?
    AND b.instrument_id = ?
    AND b.side = 'BUY'
    AND s.side = 'SELL'

    RETURNING id 
    """;
    try{Long tradeId = jdbc.queryForObject(
    sql, Long.class,
    execution.quantity(),
    execution.executionPrice(),
    Timestamp.from(execution.executedAt()),
    execution.buyOrderId(),
    execution.sellOrderId(),
    execution.instrumentId()
);
    return Trade.createTrade(tradeId,execution.buyOrderId(),execution.sellOrderId(), execution.quantity(),execution.executionPrice(),execution.executedAt());}catch(EmptyResultDataAccessException e){
        throw new IllegalArgumentException("Invalid trade execution: orders must exist, belong to the same instrument, and have BUY/SELL sides.",e);
    }
}
}