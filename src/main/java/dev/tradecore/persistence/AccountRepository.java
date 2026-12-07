package dev.tradecore.persistence;
import org.springframework.dao.EmptyResultDataAccessException;
import dev.tradecore.exception.AccountNotFoundException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
@Repository
public class AccountRepository{
private final JdbcTemplate jdbc;
public AccountRepository(JdbcTemplate jdbc){
    this.jdbc = jdbc;
}
 
public boolean reserveFunds(Long accountId, BigDecimal amount){
    if (accountId == null || amount == null || accountId <= 0 || amount.compareTo(BigDecimal.ZERO)<=0)throw new IllegalArgumentException("Invalid reservation arguments");
    int rowsUpdated = jdbc.update("""
    UPDATE accounts 
    SET reserved =reserved+ ?
    WHERE id = ?
     AND  balance - reserved >= ?
     """,
     amount,accountId,amount
     );
    return rowsUpdated == 1;
}
public BigDecimal getAvailableBalance(Long accountId){
  validateIdAccounts(accountId);
   try{ return jdbc.queryForObject("SELECT balance-reserved FROM accounts WHERE id = ?", BigDecimal.class,accountId);}catch(EmptyResultDataAccessException e){throw new AccountNotFoundException(accountId);}
}
public boolean existsById(Long accountId){
       validateIdAccounts(accountId);
       Boolean idExists =jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM accounts WHERE id = ?)",Boolean.class,accountId);
            return Boolean.TRUE.equals(idExists);
    }
 private static void validateIdAccounts(Long accountId){
      if(accountId == null || accountId <= 0)throw new IllegalArgumentException(" Invalid id");
 }   
}