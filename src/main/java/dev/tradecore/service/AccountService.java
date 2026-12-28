package dev.tradecore.service;
import java.math.BigDecimal;
import dev.tradecore.persistence.AccountRepository;
import org.springframework.stereotype.Service;

@Service
public class AccountService{
    private final AccountRepository repository;
    public AccountService(AccountRepository repository){
        this.repository = repository;
    }
public void reserveFunds(Long accountId, BigDecimal amount){
   boolean success = repository.reserveFunds(accountId,amount);
   if(!success)throw new IllegalArgumentException("Reservation failed!");
}
}