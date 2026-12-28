package dev.tradecore.persistence;

import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;

@Repository
public class InstrumentRepository{
    private final JdbcTemplate jdbc;
    public InstrumentRepository (JdbcTemplate jdbc){
        this.jdbc = jdbc;
    }
    public boolean existsById(Long instrumentId){
        if(instrumentId == null || instrumentId <= 0)throw new IllegalArgumentException(" Invalid id");
       Boolean idExists =jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM instruments WHERE id = ?)",Boolean.class,instrumentId);
            return Boolean.TRUE.equals(idExists);
    }
}