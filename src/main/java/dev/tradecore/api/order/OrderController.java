package dev.tradecore.api.order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import dev.tradecore.domain.order.Order;
import dev.tradecore.service.OrderService;
import dev.tradecore.api.order.OrderResponse;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import java.net.URI;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import dev.tradecore.service.order.CreateOrderCommand;
@RestController
@RequestMapping("/api/orders")
public class OrderController{
   private final OrderService orderService;

    public OrderController(OrderService orderService){
        this.orderService = orderService;
    }
    @GetMapping("/{id}")
public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id){
    Order order = orderService.getOrderById(id);
  
   return ResponseEntity.ok(OrderResponse.fromOrder(order));
}
@PostMapping
public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request){
CreateOrderCommand command = request.toCommand();
Long orderId = orderService.createOrder(command);
Order order = orderService.getOrderById(orderId);
return ResponseEntity.created(URI.create("/api/orders/"+ orderId)).body(OrderResponse.fromOrder(order));

}



}