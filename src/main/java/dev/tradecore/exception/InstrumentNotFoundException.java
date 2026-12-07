package dev.tradecore.exception;

public class InstrumentNotFoundException extends RuntimeException{
    public  InstrumentNotFoundException(Long instrumentId){
        super("Instrument id not found: " + instrumentId );
    }
}