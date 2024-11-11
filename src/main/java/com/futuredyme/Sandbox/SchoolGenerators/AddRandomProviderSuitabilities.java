package com.futuredyme.Sandbox.SchoolGenerators;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Sandbox.GeneratorsV2.RandomFromList;
import com.futuredyme.ServiceLayers.Repositories.PartyRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeWorkTaskTypeSuitabilityRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Consumer;

@Component
public class AddRandomProviderSuitabilities implements Consumer<Float> {
    private final ProviderRoleTypeRepository providerRoleTypeRepository;
    private final PartyRepository partyRepository;
    private final WorkTaskTypeRepository workTaskTypeRepository;
    private final ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository;

    public AddRandomProviderSuitabilities(ProviderRoleTypeRepository providerRoleTypeRepository, PartyRepository partyRepository, WorkTaskTypeRepository workTaskTypeRepository, ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository) {
        this.providerRoleTypeRepository = providerRoleTypeRepository;
        this.partyRepository = partyRepository;
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.providerRoleTypeWorkTaskTypeSuitabilityRepository = providerRoleTypeWorkTaskTypeSuitabilityRepository;
    }

    @Transactional
    @Override
    public void accept(Float percentOfSpace) {
        if (percentOfSpace > 1 || percentOfSpace < 0)
            throw new IllegalArgumentException("Must provide value between 0 and 1");

        List<ProviderRoleType> providerRoleTypes = providerRoleTypeRepository.findAll();
        List<Party> partyList = partyRepository.findAll().stream().filter(party -> !party.getProviderRoles().isEmpty()).toList();
        List<WorkTaskType> workTaskTypeList = workTaskTypeRepository.findAll();

        RandomFromList<ProviderRoleType> providerRoleTypeRandomFromList = new RandomFromList<>(providerRoleTypes);
        RandomFromList<Party> partyRandomFromList = new RandomFromList<>(partyList);
        RandomFromList<WorkTaskType> workTaskTypeRandomFromList = new RandomFromList<>(workTaskTypeList);

        int maxSpace = providerRoleTypes.size() * partyList.size() * workTaskTypeList.size();
        int totalToCreate = (int) (maxSpace * percentOfSpace);

        List<ProviderRoleTypeWorkTaskTypeSuitability> newSuitabilities = new ArrayList<>();
        Set<Set<Object>> combinationSet = new HashSet<>();

        for (int i = 0; i < totalToCreate; i++) {
            Party party = partyRandomFromList.get();
            WorkTaskType workTaskType = workTaskTypeRandomFromList.get();
            ProviderRoleType providerRoleType = providerRoleTypeRandomFromList.get();
            Set<Object> objects = Set.of(party, workTaskType, providerRoleType);
            if (!combinationSet.contains(objects)) {
                combinationSet.add(objects);
                Optional<ProviderRoleTypeWorkTaskTypeSuitability> ifNotExisting = createIfNotExisting(party, workTaskType, providerRoleType);
                ifNotExisting.map(rating -> {
                    rating.setRating(1F);
                    return rating;
                }).ifPresent(newSuitabilities::add);
            }

        }

        providerRoleTypeWorkTaskTypeSuitabilityRepository.saveAllAndFlush(newSuitabilities);

    }

    private Optional<ProviderRoleTypeWorkTaskTypeSuitability> createIfNotExisting(Party party, WorkTaskType workTaskType, ProviderRoleType providerRoleType) {
        boolean exists = providerRoleTypeWorkTaskTypeSuitabilityRepository.existsByPartyAndWorkTaskTypeAndProviderRoleType(party, workTaskType, providerRoleType);
        if (!exists) {
            return Optional.of(new ProviderRoleTypeWorkTaskTypeSuitability(party, providerRoleType, workTaskType));
        } else return Optional.empty();
    }


}
