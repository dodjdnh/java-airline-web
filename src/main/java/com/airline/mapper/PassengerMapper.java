package com.airline.mapper;

import com.airline.entity.Passenger;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface PassengerMapper {

    @Select("SELECT * FROM passenger WHERE user_id = #{userId} ORDER BY id DESC")
    List<Passenger> findByUserId(Long userId);

    @Select("SELECT * FROM passenger WHERE id = #{id} AND user_id = #{userId}")
    Passenger findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Insert("INSERT INTO passenger (user_id, name, id_card, phone) VALUES (#{userId}, #{name}, #{idCard}, #{phone})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Passenger passenger);

    @Delete("DELETE FROM passenger WHERE id = #{id} AND user_id = #{userId}")
    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
