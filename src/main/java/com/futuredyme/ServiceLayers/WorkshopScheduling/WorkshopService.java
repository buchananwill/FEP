package com.futuredyme.ServiceLayers.WorkshopScheduling;

import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery;
import com.futuredyme.ServiceProductTypeDto;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.util.List;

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
}
