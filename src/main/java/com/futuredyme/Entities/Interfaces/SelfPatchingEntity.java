package com.futuredyme.Entities.Interfaces;

import java.util.List;

public interface SelfPatchingEntity<Entity, Dto> {

    List<PatchFromDto<Entity, Dto>> getPatchOperationList();

}
