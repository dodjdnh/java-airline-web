package com.airline.service;

import com.airline.entity.Passenger;
import com.airline.mapper.PassengerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PassengerService {

    private final PassengerMapper passengerMapper;

    public List<Passenger> listByUser(Long userId) {
        return passengerMapper.findByUserId(userId);
    }

    public void add(Long userId, String name, String idCard, String phone) {
        Passenger p = new Passenger();
        p.setUserId(userId);
        p.setName(name);
        p.setIdCard(idCard);
        p.setPhone(phone);
        passengerMapper.insert(p);
    }

    public void delete(Long id, Long userId) {
        passengerMapper.deleteByIdAndUserId(id, userId);
    }
}
