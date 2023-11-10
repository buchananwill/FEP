package com.futuredyme.Spring.AcademicScheduling.Services;

import com.futuredyme.Data.Generic.Services.ServiceProductCategoryTypeClosure;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class ClosureService {

    private final SessionFactory sessionFactory;

    private final Set<ServiceProductCategoryTypeClosure> serviceProductCategoryTypeClosures = new HashSet<>();

    public ClosureService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }


}
