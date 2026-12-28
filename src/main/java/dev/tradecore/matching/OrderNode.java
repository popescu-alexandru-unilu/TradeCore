package dev.tradecore.matching;
import dev.tradecore.domain.order.Order;
class OrderNode{

 final Order order;
OrderNode prev;
OrderNode next;
PriceLevel level;
   OrderNode(Order order){
      this.order = order;
   }

}