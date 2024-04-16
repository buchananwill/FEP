package com.futuredyme.ServiceLayers.V2.Controllers.Party.Person;

import com.futuredyme.Dto.Generic.Primary.PersonDto;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Person.PersonBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Person.PersonService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/persons")
public class PersonController extends AbstractCrudBatchController<Person,
        PersonDto,
        Long
        > {

    private static final Logger logger = LoggerFactory.getLogger(PersonController.class);

    private final PersonService personService;

    private final PersonBatchService personBatchService;

    public PersonController(PersonService personService, PersonBatchService personBatchService) {
        this.personService = personService;
        this.personBatchService = personBatchService;
    }

    @Override
    protected BaseBatchService<Person, PersonDto, Long> getBatchingService() {
        return personBatchService;
    }

    @Override
    protected BaseService<Person, PersonDto, Long> getBaseService() {
        return personService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
