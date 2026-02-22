package com.example.demo.dtos.builders;

import com.example.demo.dtos.HourlyConsumptionDTO;
import com.example.demo.entities.HourlyConsumption;

public class HourlyConsumptionBuilder {
    private HourlyConsumptionBuilder(){

    }

    public static HourlyConsumptionDTO toDTO(HourlyConsumption hourlyConsumption){
        return new HourlyConsumptionDTO(hourlyConsumption.getId(), hourlyConsumption.getDevice().getId(), hourlyConsumption.getDate(), hourlyConsumption.getHour(), hourlyConsumption.getEnergyKwh());
    }
}
