package com.futuredyme.ServiceLayers.V2.Interfaces;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;

import java.util.List;

public interface SubCollectionService<
        ParentCollection extends Identifiable<ParentIdClass>,
        SubCollection extends Identifiable<SubCollectionIdClass> & SelfSerializing<SubCollection, SubColDto, SubCollectionIdClass>,
        SubCollectionReference extends Identifiable<RefIdClass>,
        ParentIdClass,
        SubCollectionIdClass,
        RefIdClass,
        SubColDto extends DtoWrapper<SubCollection, SubColDto, SubCollectionIdClass>
        > {

    List<SubColDto> getSubCollectionsByParentId(ParentIdClass parentId);

}
