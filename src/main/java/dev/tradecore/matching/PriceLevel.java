package dev.tradecore.matching;
import java.util.*;
import dev.tradecore.domain.order.Order;

class PriceLevel{
    //Linked list internals (head, tail, size)
    //only PriceLevel should touch them, since this is where bugs live
   
    //Method	Returns	Does	Cost
//PriceLevel()	n/a	connects head.next = tail and tail.prev = head	O(1)
//boolean isEmpty()	boolean	size == 0	O(1)
//int size()	int	returns size	O(1)
//OrderNode peekFirst()	node or null	front node, doesn't remove it	O(1)
//OrderNode addLast(Order order)	the new node	creates the node, sets its level, links it before tail, size++	O(1)
//void unlink(OrderNode node)	nothing	removes that node from anywhere, size--	O(1)
//OrderNode pollFirst()	node or null	peekFirst plus unlink	O(1)
//void checkInvariants()	nothing	throws IllegalStateException if broken	O(n), tests only
//List<Long> ids()	list	order ids front to back	O(n), tests only
//addLast must return the node. OrderBook.add stores it in index. If it returned void, you'd have no handle.
// unlink should set node.level = null along with prev and next. That's useful for the next point.
// unlink should guard its input. Start with: if node.level != this, throw IllegalArgumentException. This one check catches three bugs: unlinking a node from the wrong level, unlinking twice (level is already null), and unlinking a sentinel (its level was never set).
// pollFirst returns null on an empty level, matching ArrayDeque.pollFirst behaviour.
// peekFirst returns null when empty, via isEmpty(), not by returning head.next, because that would return the tail sentinel.
private int size = 0;
private final OrderNode head = new OrderNode(null);
private final OrderNode tail = new OrderNode(null);
PriceLevel(){
   head.next = tail;
tail.prev = head;
}
 boolean isEmpty(){
    return size == 0 ;
}
 int size(){
    return size;
}
 OrderNode addLast(Order order){
    OrderNode curr = new OrderNode(order);
    curr.level = this;
    OrderNode last = tail.prev;
    last.next =curr;
    curr.prev = last;
    curr.next=tail;
    tail.prev = curr;
    size++;
    return curr;

    
}
OrderNode peekFirst(){
   return isEmpty() ? null : head.next;
}
 void unlink(OrderNode node){
    if(node.level != this)throw new IllegalArgumentException("Not at the right level");
    node.prev.next=node.next;
    node.next.prev = node.prev;
    node.next=null;
    node.prev = null;
    node.level =null;
    size--;
}
OrderNode pollFirst(){
  OrderNode first = peekFirst();
   if(first == null)return null;
   unlink(first);
   return first;
}

void checkInvariants() {

    if (head == null || tail == null) {
        throw new IllegalStateException("Sentinels cannot be null");
    }

    if (head.prev != null) {
        throw new IllegalStateException("head.prev should be null");
    }

    if (tail.next != null) {
        throw new IllegalStateException("tail.next should be null");
    }

    if (head.next == null || tail.prev == null) {
        throw new IllegalStateException("Broken boundary links");
    }

    if (size < 0) {
        throw new IllegalStateException("Size cannot be negative");
    }

    List<OrderNode> forward = new ArrayList<>();

    OrderNode curr = head;

    while (curr != tail) {

        if (curr == null) {
            throw new IllegalStateException("Hit null walking forward");
        }

        if (forward.size() > size) {
            throw new IllegalStateException("Forward cycle detected");
        }

        if (curr.next == null) {
            throw new IllegalStateException("Broken next link");
        }

        if (curr.next.prev != curr) {
            throw new IllegalStateException("Broken reciprocal links");
        }

        curr = curr.next;

        if (curr != tail) {
            forward.add(curr);
        }
    }

    List<OrderNode> backward = new ArrayList<>();

    curr = tail;

    while (curr != head) {

        if (curr == null) {
            throw new IllegalStateException("Hit null walking backward");
        }

        if (backward.size() > size) {
            throw new IllegalStateException("Backward cycle detected");
        }

        if (curr.prev == null) {
            throw new IllegalStateException("Broken prev link");
        }

        if (curr.prev.next != curr) {
            throw new IllegalStateException("Broken reciprocal links");
        }

        curr = curr.prev;

        if (curr != head) {
            backward.add(curr);
        }
    }

    if (forward.size() != size) {
        throw new IllegalStateException("Forward count does not match size");
    }

    if (backward.size() != size) {
        throw new IllegalStateException("Backward count does not match size");
    }

    for (int i = 0; i < size; i++) {

        if (forward.get(i) != backward.get(size - 1 - i)) {
            throw new IllegalStateException(
                "Forward and backward walks disagree at position " + i
            );
        }
    }
}


}