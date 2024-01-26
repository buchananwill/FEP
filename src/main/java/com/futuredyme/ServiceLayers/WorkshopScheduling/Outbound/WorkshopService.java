package com.futuredyme.ServiceLayers.WorkshopScheduling.Outbound;

import com.futuredyme.DomainData.WorkshopScheduling.Entities.WorkshopTaskDto;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.CycleDto;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspan;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.CycleSubspanDto;
import com.futuredyme.ServiceLayers.Inbound.HibernateQuery;
import com.futuredyme.ServiceProductTypeDto;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;

@Service
public class WorkshopService {

    private final SessionFactory sessionFactory;

    public WorkshopService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<ServiceProductTypeDto> getAllServiceProductTypes() {
        try (Session session = sessionFactory.openSession()) {
            List<ServiceProductType> allServiceProductTypes = HibernateQuery.findAllServiceProductTypes(session);
            List<ServiceProductTypeDto> list = allServiceProductTypes.stream().map(ServiceProductTypeDto::new).toList();
            return list;
        }
    }

    public CycleDto getAllCycleSubspans(Integer cycleId) {
        try (Session session = sessionFactory.openSession()) {
            List<CycleSubspan> allCycleSubspans = HibernateQuery.findAllCycleSubspans(session, cycleId);
            List<CycleSubspanDto> list = allCycleSubspans.stream().sorted().map(CycleSubspanDto::extract).toList();
            return Optional.ofNullable(allCycleSubspans.get(0)).map(CycleSubspan::getParentCycle).map(cycle -> new CycleDto(
                    cycle.getId(),
                    list,
                    cycle.getCycleLengthInDays(),
                    cycle.getCycleDayZero()
            )).orElse(new CycleDto(cycleId, new ArrayList<>(), 0, DayOfWeek.MONDAY));
        }
    }


}
