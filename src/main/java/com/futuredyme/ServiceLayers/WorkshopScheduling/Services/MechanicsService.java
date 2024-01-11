package com.futuredyme.ServiceLayers.WorkshopScheduling.Services;

import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderRole;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.MechanicDto;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MechanicsService {

    private final SessionFactory sessionFactory;

    public MechanicsService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<MechanicDto> getAllMechanics() {
        try (Session session = sessionFactory.openSession()) {
            List<ProviderRole> providerRoleList = HibernateQuery.findProviderRolesByName(session, "Mechanic");
            List<MechanicDto> list = providerRoleList.stream().map(MechanicDto::extract).toList();
            return list;
        }
    }

}
