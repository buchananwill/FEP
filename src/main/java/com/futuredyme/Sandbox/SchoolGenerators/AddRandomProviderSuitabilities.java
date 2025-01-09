package com.futuredyme.Sandbox.SchoolGenerators;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import com.futuredyme.Sandbox.GeneratorsV2.RandomFromList;
import com.futuredyme.ServiceLayers.Repositories.PartyRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeWorkTypeSuitabilityRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTypeRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Consumer;

@Component
public class AddRandomProviderSuitabilities implements Consumer<Float> {
    private final ProviderRoleTypeRepository providerRoleTypeRepository;
    private final PartyRepository partyRepository;
    private final WorkTypeRepository workTypeRepository;
    private final ProviderRoleTypeWorkTypeSuitabilityRepository providerRoleTypeWorkTypeSuitabilityRepository;

    public AddRandomProviderSuitabilities(ProviderRoleTypeRepository providerRoleTypeRepository, PartyRepository partyRepository, WorkTypeRepository workTypeRepository, ProviderRoleTypeWorkTypeSuitabilityRepository providerRoleTypeWorkTypeSuitabilityRepository) {
        this.providerRoleTypeRepository = providerRoleTypeRepository;
        this.partyRepository = partyRepository;
        this.workTypeRepository = workTypeRepository;
        this.providerRoleTypeWorkTypeSuitabilityRepository = providerRoleTypeWorkTypeSuitabilityRepository;
    }

    @Transactional
    @Override
    public void accept(Float percentOfSpace) {
        if (percentOfSpace > 1 || percentOfSpace < 0)
            throw new IllegalArgumentException("Must provide value between 0 and 1");

        List<ProviderRoleType> providerRoleTypes = providerRoleTypeRepository.findAll();
        List<Party> partyList = partyRepository.findAll().stream().filter(party -> !party.getProviderRoles().isEmpty()).toList();
        List<WorkType> workTypeList = workTypeRepository.findAll();

        RandomFromList<ProviderRoleType> providerRoleTypeRandomFromList = new RandomFromList<>(providerRoleTypes);
        RandomFromList<Party> partyRandomFromList = new RandomFromList<>(partyList);
        RandomFromList<WorkType> workTaskTypeRandomFromList = new RandomFromList<>(workTypeList);

        int maxSpace = providerRoleTypes.size() * partyList.size() * workTypeList.size();
        int totalToCreate = (int) (maxSpace * percentOfSpace);

        List<ProviderRoleTypeWorkTypeSuitability> newSuitabilities = new ArrayList<>();
        Set<Set<Object>> combinationSet = new HashSet<>();

        for (int i = 0; i < totalToCreate; i++) {
            Party party = partyRandomFromList.get();
            WorkType workType = workTaskTypeRandomFromList.get();
            ProviderRoleType providerRoleType = providerRoleTypeRandomFromList.get();
            Set<Object> objects = Set.of(party, workType, providerRoleType);
            if (!combinationSet.contains(objects)) {
                combinationSet.add(objects);
                Optional<ProviderRoleTypeWorkTypeSuitability> ifNotExisting = createIfNotExisting(party, workType, providerRoleType);
                ifNotExisting.map(rating -> {
                    rating.setRating(1F);
                    return rating;
                }).ifPresent(newSuitabilities::add);
            }

        }

        providerRoleTypeWorkTypeSuitabilityRepository.saveAllAndFlush(newSuitabilities);

    }

    private Optional<ProviderRoleTypeWorkTypeSuitability> createIfNotExisting(Party party, WorkType workType, ProviderRoleType providerRoleType) {
        boolean exists = providerRoleTypeWorkTypeSuitabilityRepository.existsByPartyAndWorkTypeAndProviderRoleType(party, workType, providerRoleType);
        if (!exists) {
            return Optional.of(new ProviderRoleTypeWorkTypeSuitability(party, providerRoleType, workType));
        } else return Optional.empty();
    }


}
