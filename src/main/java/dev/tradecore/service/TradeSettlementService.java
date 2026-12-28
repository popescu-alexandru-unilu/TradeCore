package dev.tradecore.service;

import java.math.BigDecimal;
import dev.tradecore.domain.order.Order;
import dev.tradecore.exception.OrderNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.RoundingMode;
import dev.tradecore.persistence.AccountRepository;
import dev.tradecore.persistence.InstrumentRepository;
import dev.tradecore.persistence.OrderRepository;

import dev.tradecore.domain.order.OrderSide;
import dev.tradecore.service.order.CreateOrderCommand;

import dev.tradecore.exception.AccountNotFoundException;
import dev.tradecore.exception.InstrumentNotFoundException;

public class TradeSettlementService{

}