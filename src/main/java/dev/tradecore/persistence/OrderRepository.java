package dev.tradecore.persistence;
import java.math.BigDecimal;
import dev.tradecore.domain.order.OrderSide;
import java.util.Optional;
import org.springframework.jdbc.core.RowMapper;
import dev.tradecore.domain.order.Order;
import dev.tradecore.domain.order.OrderStatus;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;

@Repository
public  class OrderRepository{
    private final JdbcTemplate jdbc;
    public OrderRepository(JdbcTemplate jdbc){
        this.jdbc = jdbc;

    }
    public Long save(  Long accountId,
    Long instrumentId,
    OrderSide side,
    BigDecimal quantity,
    BigDecimal limitPrice){
    String sql = """
    INSERT INTO orders(account_id,instrument_id,side,quantity,limit_price) VALUES(?,?,?,?,?) RETURNING id 
    """;
      return jdbc.queryForObject(sql,Long.class,accountId,instrumentId,side.name(),quantity,limitPrice );
    }
    public Optional<Order>findById(Long id){
        if(id == null || id <= 0)throw new IllegalArgumentException("Invalid order ID");
       String sql = """ 
       SELECT  id, account_id, instrument_id, side, quantity, limit_price, filled_quantity,status
        FROM orders
        WHERE id = ?
       """;
       return jdbc.query(sql,rowMapper,id).stream().findFirst();
    }
    private final static RowMapper<Order> rowMapper=(rs,rowNum)-> Order.rehydrate(
        rs.getLong("id"),
        rs.getLong("account_id"),
        rs.getLong("instrument_id"),
        OrderSide.valueOf(rs.getString("side")),
        rs.getBigDecimal("quantity"),
        rs.getBigDecimal("limit_price"),
        rs.getBigDecimal("filled_quantity"),
        OrderStatus.valueOf(rs.getString("status"))
    );

}