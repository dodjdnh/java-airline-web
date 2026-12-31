package com.airline.service;

import com.airline.entity.Flight;
import com.airline.entity.Passenger;
import com.airline.entity.TicketOrder;
import com.airline.mapper.FlightMapper;
import com.airline.mapper.PassengerMapper;
import com.airline.mapper.TicketOrderMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private TicketOrderMapper orderMapper;
    @Mock
    private FlightMapper flightMapper;
    @Mock
    private PassengerMapper passengerMapper;

    @InjectMocks
    private OrderService orderService;

    @Test
    void bookTicket_success_deductsSeatAndCreatesUnpaidOrder() {
        Passenger p = new Passenger();
        p.setId(10L);
        p.setUserId(1L);

        Flight f = new Flight();
        f.setId(20L);
        f.setStatus("ON_TIME");
        f.setEcoPrice(new BigDecimal("860.00"));

        when(passengerMapper.findByIdAndUserId(10L, 1L)).thenReturn(p);
        when(flightMapper.findById(20L)).thenReturn(f);
        when(flightMapper.deductEcoSeat(20L)).thenReturn(1);

        TicketOrder order = orderService.bookTicket(1L, 10L, 20L, "ECONOMY");

        assertEquals("UNPAID", order.getStatus());
        assertEquals(new BigDecimal("860.00"), order.getPrice());
        verify(orderMapper, times(1)).insert(any(TicketOrder.class));
    }

    @Test
    void bookTicket_noSeats_throwsToTriggerRollback() {
        Passenger p = new Passenger();
        p.setId(10L);
        p.setUserId(1L);

        Flight f = new Flight();
        f.setId(20L);
        f.setStatus("ON_TIME");

        when(passengerMapper.findByIdAndUserId(10L, 1L)).thenReturn(p);
        when(flightMapper.findById(20L)).thenReturn(f);
        when(flightMapper.deductBusSeat(20L)).thenReturn(0);

        assertThrows(IllegalStateException.class,
                () -> orderService.bookTicket(1L, 10L, 20L, "BUSINESS"));
        verify(orderMapper, never()).insert(any());
    }

    @Test
    void refundOrder_restoresSeatAtomically() {
        TicketOrder order = new TicketOrder();
        order.setId(5L);
        order.setUserId(1L);
        order.setFlightId(20L);
        order.setCabinType("ECONOMY");
        order.setPrice(new BigDecimal("860.00"));
        order.setStatus("PAID");

        when(orderMapper.findById(5L)).thenReturn(order);
        when(orderMapper.markRefunded(eq(5L), any())).thenReturn(1);

        orderService.refundOrder(5L, 1L);

        verify(flightMapper, times(1)).restoreEcoSeat(20L);
    }

    @Test
    void rescheduleOrder_newFlightFull_throwsWithoutRestoringOldSeat() {
        TicketOrder order = new TicketOrder();
        order.setId(5L);
        order.setUserId(1L);
        order.setFlightId(20L);
        order.setCabinType("ECONOMY");
        order.setStatus("PAID");

        Flight newFlight = new Flight();
        newFlight.setId(30L);
        newFlight.setStatus("ON_TIME");

        when(orderMapper.findById(5L)).thenReturn(order);
        when(flightMapper.findById(30L)).thenReturn(newFlight);
        when(flightMapper.deductBusSeat(30L)).thenReturn(0);

        assertThrows(IllegalStateException.class,
                () -> orderService.rescheduleOrder(5L, 1L, 30L, "BUSINESS"));
        verify(flightMapper, never()).restoreEcoSeat(any());
        verify(orderMapper, never()).updateForReschedule(any(), any(), any(), any(), any());
    }
}
