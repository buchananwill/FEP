package com.futuredyme.ServiceLayers.WorkshopScheduling.Outbound;

import com.futuredyme.Data.Generic.Time.CycleSubspan;
import com.futuredyme.Data.Generic.WorkScheduling.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.Database.Hibernate.Find;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.CycleDto;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.CycleSubspanDto;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.ServiceProductTypeDto;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Profile("update-workshop")
public class WorkshopService {

    private final SessionFactory sessionFactory;

    private final WorkTaskTypeRepository workTaskTypeRepository;

    public WorkshopService(SessionFactory sessionFactory, WorkTaskTypeRepository workTaskTypeRepository) {
        this.sessionFactory = sessionFactory;
        this.workTaskTypeRepository = workTaskTypeRepository;
    }



    public List<ServiceProductTypeDto> getAllServiceProductTypes() {
        return workTaskTypeRepository.findAll().stream().map(ServiceProductTypeDto::new).toList();

//        try (Session session = sessionFactory.openSession()) {
//            List<WorkTaskType> allWorkTaskTypes = HibernateFind.findAllServiceProductTypes(session);
//            List<ServiceProductTypeDto> list = allWorkTaskTypes.stream().map(ServiceProductTypeDto::new).toList();
//            return list;
//        }
    }

    public CycleDto getAllCycleSubspans(Integer cycleId) {
        try (Session session = sessionFactory.openSession()) {
            List<CycleSubspan> allCycleSubspans = Find.findAllCycleSubspans(session, cycleId);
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
