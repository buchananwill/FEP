package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound;

import com.futuredyme.Data.Generic.Services.ServiceProductCategoryTypeClosure;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class ClosureManager {

    private final SessionFactory sessionFactory;

    private final Set<ServiceProductCategoryTypeClosure> serviceProductCategoryTypeClosures = new HashSet<>();

    public ClosureManager(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }


}
