package com.airline.mapper;

import com.airline.entity.Flight;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;

@Mapper
public interface FlightMapper {

    @Select("""
            <script>
            SELECT * FROM flight
            <where>
                <if test="origin != null and origin != ''">
                    AND origin LIKE CONCAT('%', #{origin}, '%')
                </if>
                <if test="destination != null and destination != ''">
                    AND destination LIKE CONCAT('%', #{destination}, '%')
                </if>
                <if test="departDate != null and departDate != ''">
                    AND DATE(depart_time) = #{departDate}
                </if>
            </where>
            ORDER BY depart_time ASC
            </script>
            """)
    List<Flight> search(@Param("origin") String origin,
                        @Param("destination") String destination,
                        @Param("departDate") String departDate);

    @Select("SELECT * FROM flight ORDER BY depart_time ASC")
    List<Flight> findAll();

    @Select("SELECT * FROM flight WHERE id = #{id}")
    Flight findById(Long id);

    @Insert("INSERT INTO flight (flight_no, origin, destination, depart_time, arrive_time, " +
            "eco_price, eco_seats, bus_price, bus_seats, status) " +
            "VALUES (#{flightNo}, #{origin}, #{destination}, #{departTime}, #{arriveTime}, " +
            "#{ecoPrice}, #{ecoSeats}, #{busPrice}, #{busSeats}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Flight flight);

    @Update("UPDATE flight SET flight_no=#{flightNo}, origin=#{origin}, destination=#{destination}, " +
            "depart_time=#{departTime}, arrive_time=#{arriveTime}, eco_price=#{ecoPrice}, " +
            "eco_seats=#{ecoSeats}, bus_price=#{busPrice}, bus_seats=#{busSeats}, status=#{status} " +
            "WHERE id=#{id}")
    int update(Flight flight);

    @Delete("DELETE FROM flight WHERE id = #{id}")
    int deleteById(Long id);

    @Update("UPDATE flight SET eco_seats = eco_seats - 1 WHERE id = #{id} AND eco_seats > 0 AND status != 'CANCELLED'")
    int deductEcoSeat(Long id);

    @Update("UPDATE flight SET bus_seats = bus_seats - 1 WHERE id = #{id} AND bus_seats > 0 AND status != 'CANCELLED'")
    int deductBusSeat(Long id);

    @Update("UPDATE flight SET eco_seats = eco_seats + 1 WHERE id = #{id}")
    int restoreEcoSeat(Long id);

    @Update("UPDATE flight SET bus_seats = bus_seats + 1 WHERE id = #{id}")
    int restoreBusSeat(Long id);
}
