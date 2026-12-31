package com.airline.service;

import com.airline.entity.Flight;
import com.airline.entity.Passenger;
import com.airline.entity.TicketOrder;
import com.airline.mapper.FlightMapper;
import com.airline.mapper.PassengerMapper;
import com.airline.mapper.TicketOrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final DateTimeFormatter ORDER_TIME_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final TicketOrderMapper orderMapper;
    private final FlightMapper flightMapper;
    private final PassengerMapper passengerMapper;

    public List<TicketOrder> listByUser(Long userId) {
        return orderMapper.findByUserId(userId);
    }

    public List<TicketOrder> listAll() {
        return orderMapper.findAll();
    }

    public TicketOrder findById(Long id) {
        return orderMapper.findById(id);
    }

    /**
     * 订票核心事务：校验乘机人与航班 -> 原子扣减对应舱位余票（防超卖） -> 创建待支付订单
     */
    @Transactional(rollbackFor = Exception.class)
    public TicketOrder bookTicket(Long userId, Long passengerId, Long flightId, String cabinType) {
        Passenger passenger = passengerMapper.findByIdAndUserId(passengerId, userId);
        if (passenger == null) {
            throw new IllegalArgumentException("无效的乘机人信息");
        }
        Flight flight = flightMapper.findById(flightId);
        if (flight == null || "CANCELLED".equals(flight.getStatus())) {
            throw new IllegalArgumentException("航班不存在或已取消");
        }

        BigDecimal price = deductSeatAndResolvePrice(flight, cabinType);

        TicketOrder order = new TicketOrder();
        order.setOrderNo("ORD" + LocalDateTime.now().format(ORDER_TIME_FMT)
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
        order.setUserId(userId);
        order.setPassengerId(passengerId);
        order.setFlightId(flightId);
        order.setCabinType(cabinType);
        order.setPrice(price);
        order.setStatus("UNPAID");
        order.setRemark("下单锁座成功，请尽快完成模拟支付");
        orderMapper.insert(order);
        return order;
    }

    /**
     * 模拟支付出票
     */
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long orderId, Long userId) {
        TicketOrder order = requireOwnedOrder(orderId, userId);
        if (!"UNPAID".equals(order.getStatus())) {
            throw new IllegalStateException("仅待支付订单可执行支付");
        }
        String ticketNo = "ETK" + System.currentTimeMillis() % 100000000L;
        if (orderMapper.markPaid(orderId, ticketNo) != 1) {
            throw new IllegalStateException("订单状态已变更，支付失败");
        }
    }

    /**
     * 退票核心事务：更新订单为已退票 + 原子恢复原航班对应舱位余票
     */
    @Transactional(rollbackFor = Exception.class)
    public void refundOrder(Long orderId, Long userId) {
        TicketOrder order = requireOwnedOrder(orderId, userId);
        if ("REFUNDED".equals(order.getStatus())) {
            throw new IllegalStateException("该订单已退票");
        }
        String remark = "PAID".equals(order.getStatus())
                ? "已全额退票，金额 " + order.getPrice() + " 元已原路退回"
                : "未支付订单已取消并释放座位";
        if (orderMapper.markRefunded(orderId, remark) != 1) {
            throw new IllegalStateException("退票失败，请刷新订单状态");
        }
        restoreSeat(order.getFlightId(), order.getCabinType());
    }

    /**
     * 改签核心事务：同一事务内恢复原航班余票 + 扣减新航班余票（失败全部回滚） + 计算差价并更新订单
     */
    @Transactional(rollbackFor = Exception.class)
    public void rescheduleOrder(Long orderId, Long userId, Long newFlightId, String newCabinType) {
        TicketOrder order = requireOwnedOrder(orderId, userId);
        if (!"PAID".equals(order.getStatus())) {
            throw new IllegalStateException("仅已出票订单支持改签");
        }
        if (order.getFlightId().equals(newFlightId) && order.getCabinType().equals(newCabinType)) {
            throw new IllegalArgumentException("新航班与原航班舱位完全相同，无需改签");
        }

        Flight newFlight = flightMapper.findById(newFlightId);
        if (newFlight == null || "CANCELLED".equals(newFlight.getStatus())) {
            throw new IllegalArgumentException("目标航班不存在或已取消");
        }

        // 1. 先扣减目标航班余票（若余票不足直接抛异常回滚）
        BigDecimal newPrice = deductSeatAndResolvePrice(newFlight, newCabinType);
        // 2. 释放原航班余票
        restoreSeat(order.getFlightId(), order.getCabinType());

        // 3. 计算差价并更新订单
        BigDecimal diff = newPrice.subtract(order.getPrice());
        String diffNote;
        if (diff.compareTo(BigDecimal.ZERO) > 0) {
            diffNote = "改签补差价 +" + diff + " 元";
        } else if (diff.compareTo(BigDecimal.ZERO) < 0) {
            diffNote = "改签退差价 " + diff.abs() + " 元";
        } else {
            diffNote = "改签平价变更";
        }

        if (orderMapper.updateForReschedule(orderId, newFlightId, newCabinType, newPrice, diffNote) != 1) {
            throw new IllegalStateException("改签更新订单失败");
        }
    }

    private TicketOrder requireOwnedOrder(Long orderId, Long userId) {
        TicketOrder order = orderMapper.findById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("订单不存在或无权操作");
        }
        return order;
    }

    private BigDecimal deductSeatAndResolvePrice(Flight flight, String cabinType) {
        if ("BUSINESS".equals(cabinType)) {
            if (flightMapper.deductBusSeat(flight.getId()) != 1) {
                throw new IllegalStateException("商务舱余票不足，操作已回滚");
            }
            return flight.getBusPrice();
        }
        if ("ECONOMY".equals(cabinType)) {
            if (flightMapper.deductEcoSeat(flight.getId()) != 1) {
                throw new IllegalStateException("经济舱余票不足，操作已回滚");
            }
            return flight.getEcoPrice();
        }
        throw new IllegalArgumentException("不支持的舱位类型: " + cabinType);
    }

    private void restoreSeat(Long flightId, String cabinType) {
        if ("BUSINESS".equals(cabinType)) {
            flightMapper.restoreBusSeat(flightId);
        } else {
            flightMapper.restoreEcoSeat(flightId);
        }
    }
}
