package com.airline.service;

import com.airline.entity.Flight;
import com.airline.mapper.FlightMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FlightService {

    private final FlightMapper flightMapper;

    public List<Flight> search(String origin, String destination, String departDate) {
        return flightMapper.search(origin, destination, departDate);
    }

    public List<Flight> findAll() {
        return flightMapper.findAll();
    }

    public Flight findById(Long id) {
        return flightMapper.findById(id);
    }

    public void save(Flight flight) {
        if (flight.getStatus() == null || flight.getStatus().isBlank()) {
            flight.setStatus("ON_TIME");
        }
        if (flight.getId() == null) {
            flightMapper.insert(flight);
        } else {
            flightMapper.update(flight);
        }
    }

    public void delete(Long id) {
        flightMapper.deleteById(id);
    }
}
