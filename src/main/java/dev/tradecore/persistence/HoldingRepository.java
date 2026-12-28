package dev.tradecore.persistence;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;

@Repository
public class HoldingRepository{
private final JdbcTemplate jdbc;
public HoldingRepository(JdbcTemplate jdbc){
    this.jdbc = jdbc;
}
public boolean reserve(Long accountId, Long instrumentId, BigDecimal quantity){
   validateIdAndAmount(accountId,instrumentId,quantity);
    int rowsUpdated = jdbc.update("""
    UPDATE account_holdings
    SET reserved= reserved + ?
    WHERE account_id = ?
    AND instrument_id = ?
    AND quantity - reserved >= ?
    """,
    quantity,accountId,instrumentId,quantity
    );
    return rowsUpdated == 1;
}
public boolean debitReserved(Long accountId,Long instrumentId,BigDecimal quantity){
 validateIdAndAmount(accountId,instrumentId,quantity);
 int rowsUpdated = jdbc.update("""
 UPDATE account_holdings
 SET reserved = reserved - ?,
 quantity = quantity - ?
 WHERE account_id = ?
 AND instrument_id = ?
 AND reserved >= ?
 """,
 quantity,quantity,accountId,instrumentId,quantity);
 return rowsUpdated == 1;
}
public void credit (Long accountId,Long instrumentId,BigDecimal quantity){
     validateIdAndAmount(accountId,instrumentId,quantity);
     String sql = """
     INSERT INTO account_holdings(account_id, instrument_id, quantity) VALUES (?,?,?)
     ON CONFLICT (account_id, instrument_id)
     DO UPDATE SET 
     quantity = account_holdings.quantity + EXCLUDED.quantity



     """;
     jdbc.update(sql,accountId, instrumentId, quantity);
}
public boolean release (Long accountId,Long instrumentId,BigDecimal quantity){
     validateIdAndAmount(accountId,instrumentId,quantity);
     int rowsUpdated = jdbc.update("""
     UPDATE account_holdings
     SET reserved = reserved - ?
     WHERE account_id = ?
     AND instrument_id = ?
     ANd reserved >= ?
     """,quantity,accountId,instrumentId,quantity);
     return rowsUpdated == 1;
}
private static void validateIdAndAmount(Long accountId,Long instrumentId,BigDecimal quantity){
     if (accountId == null || instrumentId == null || quantity == null || accountId <= 0 || instrumentId <= 0|| quantity.compareTo(BigDecimal.ZERO)<=0)throw new IllegalArgumentException("Invalid reservation arguments");
}

}