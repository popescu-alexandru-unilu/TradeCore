package dev.tradecore.persistence;
import org.springframework.jdbc.core.JdbcTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
@SpringBootTest
@Testcontainers
public class AccountRepositoryIntegrationTest{
@Autowired
private AccountRepository repository;
@Autowired
private JdbcTemplate jdbc;
 @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
        new PostgreSQLContainer("postgres:17");
@Test
void shouldUpdateAvailableBalanceAfterReservation(){
Long accId = jdbc.queryForObject("""
INSERT INTO accounts(balance,reserved) VALUES(?, ?)
RETURNING id 
""",Long.class,BigDecimal.valueOf(100),BigDecimal.valueOf(25));
boolean success = repository.reserveFunds(accId,BigDecimal.valueOf(20));

BigDecimal aval = repository.getAvailableBalance(accId);
assertEquals(0,aval.compareTo(BigDecimal.valueOf(55)));
assertTrue(success);
}

}