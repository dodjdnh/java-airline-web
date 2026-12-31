package com.airline.mapper;

import com.airline.entity.TicketOrder;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface TicketOrderMapper {

    @Select("""
            SELECT o.*, f.flight_no, f.origin, f.destination, f.depart_time,
                   p.name AS passenger_name, u.username
            FROM ticket_order o
            JOIN flight f ON o.flight_id = f.id
            JOIN passenger p ON o.passenger_id = p.id
            JOIN `user` u ON o.user_id = u.id
            WHERE o.user_id = #{userId}
            ORDER BY o.created_at DESC
            """)
    List<TicketOrder> findByUserId(Long userId);

    @Select("""
            SELECT o.*, f.flight_no, f.origin, f.destination, f.depart_time,
                   p.name AS passenger_name, u.username
            FROM ticket_order o
            JOIN flight f ON o.flight_id = f.id
            JOIN passenger p ON o.passenger_id = p.id
            JOIN `user` u ON o.user_id = u.id
            ORDER BY o.created_at DESC
            """)
    List<TicketOrder> findAll();

    @Select("SELECT * FROM ticket_order WHERE id = #{id}")
    TicketOrder findById(Long id);

    @Insert("INSERT INTO ticket_order (order_no, user_id, passenger_id, flight_id, cabin_type, price, status, remark) " +
            "VALUES (#{orderNo}, #{userId}, #{passengerId}, #{flightId}, #{cabinType}, #{price}, #{status}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TicketOrder order);

    @Update("UPDATE ticket_order SET status = 'PAID', ticket_no = #{ticketNo} WHERE id = #{id} AND status = 'UNPAID'")
    int markPaid(@Param("id") Long id, @Param("ticketNo") String ticketNo);

    @Update("UPDATE ticket_order SET status = 'REFUNDED', remark = #{remark} WHERE id = #{id} AND status IN ('UNPAID', 'PAID')")
    int markRefunded(@Param("id") Long id, @Param("remark") String remark);

    @Update("UPDATE ticket_order SET flight_id = #{newFlightId}, cabin_type = #{newCabinType}, " +
            "price = #{newPrice}, remark = #{remark} WHERE id = #{id} AND status = 'PAID'")
    int updateForReschedule(@Param("id") Long id,
                            @Param("newFlightId") Long newFlightId,
                            @Param("newCabinType") String newCabinType,
                            @Param("newPrice") BigDecimal newPrice,
                            @Param("remark") String remark);
}
