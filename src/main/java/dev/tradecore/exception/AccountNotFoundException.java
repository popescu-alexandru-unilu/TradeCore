package dev.tradecore.exception;

public class AccountNotFoundException extends RuntimeException{
    public  AccountNotFoundException(Long accountId){
        super("Account id not found: " + accountId );
    }
}