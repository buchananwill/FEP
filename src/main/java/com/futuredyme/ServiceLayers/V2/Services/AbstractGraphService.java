package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.Dto.GenericNestedDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.NestedDto;
import com.futuredyme.Entities.Closures.Closure;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Closures.SubGraphCloner;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Utils.Graph.GenericClosureService;
import com.futuredyme.ServiceLayers.Utils.Graph.GraphDtoBuilder;
import com.futuredyme.ServiceLayers.Utils.Graph.GraphDtoUpdater;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import jakarta.persistence.EntityNotFoundException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Procedural code makes it easy to add new functions without changing the existing data structures.
 * OO code, on the other hand, makes it easy to new classes without changing existing functions.
 * Procedural code makes it hard to add new data structures, because all the functions must change.
 * OO code makes it hard to add new functions, because all the classes must change.
 * */
public abstract class AbstractGraphService<
        Entity extends SelfSerializing<Entity, Dto, Long> & ClosureNode<Entity, EntityClosure>,
        Dto extends DtoWrapper<Entity, Dto, Long> & LongIdentifiable,
        EntityClosure extends Closure<Entity, EntityClosure>> implements GraphService<Dto> {

    protected void attachEntitiesToParents(@NotNull NestedDto<Dto> nestedDto, @NotNull Map<Dto, Entity> dtoEntityMap) {
        Entity parentEntity = dtoEntityMap.get(nestedDto.getData());
        for (NestedDto<Dto> child : nestedDto.getChildren()) {
            Entity childEntity = dtoEntityMap.get(child.getData());
            childEntity.getClosureManager().attachToParent(parentEntity);
            attachEntitiesToParents(child, dtoEntityMap);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public GraphDto<Dto> getGraph() {
        List<Entity> all = getBaseService().getRepository().findAll();
        return getGraphDtoFromEntityList(all);
    }

    protected GraphDto<Dto> getGraphDtoFromEntityList(List<Entity> all) {
        return getGraphDtoBuilder().getExhaustiveGraphDto(all);
    }

    @Transactional
    @Override
    public GraphDto<Dto> putGraphDto(GraphDtoPutRequestBody<Dto> graphDtoPutRequestBody) {
        return getGraphDtoUpdater().putGraphDto(graphDtoPutRequestBody);
    }

    @Override
    @Transactional
    public GraphDto<Dto> postNestedEntityTree(GenericNestedDto<Dto> nestedDto) {
        List<Dto> flattened = new ArrayList<>();
        flattenToList(nestedDto, flattened);
        Map<Dto, Entity> dtoToEntityMap = getBaseService().createEntitiesAndReturnMap(flattened);
        attachEntitiesToParents(nestedDto, dtoToEntityMap);
        Entity entity = dtoToEntityMap.get(nestedDto.getData());
        getBaseService().getRepository().flush();
        return getGraphDtoBuilder().getGraphFromRoot(entity);
    }

    @Override
    public List<GenericNestedDto<Dto>> getNestedEntityTreeList() {
        return getBaseService().getRepository().findAll().stream().map(this::toGenericNestedEntity).toList();
    }


    @Override
    public List<GenericNestedDto<Dto>> getNestedEntityTreeList(List<Long> idList) {
        return getBaseService().getRepository().findAllById(idList).stream().map(this::toGenericNestedEntity).toList();
    }

    protected GenericNestedDto<Dto> toGenericNestedEntity(Entity entity) {
        List<GenericNestedDto<Dto>> list = entity.getClosuresAsParent()
                .stream()
                .filter(c -> c.getDepth().equals(1))
                .map(Closure::getChild)
                .map(this::toGenericNestedEntity)
                .toList();
        return new GenericNestedDto<>(entity.convertToDto(), list);
    }

    @Override
    @Transactional
    public List<GraphDto<Dto>> postNestedEntityTreeList(List<GenericNestedDto<Dto>> nestedDtoList) {
        return nestedDtoList.stream()
                .map(this::postNestedEntityTree)
                .toList();
    }

    private void flattenToList(NestedDto<Dto> nestedDto, List<Dto> flattened) {
        flattened.add(nestedDto.getData());
        nestedDto.getChildren().forEach(child -> flattenToList(child, flattened));
    }

    @Override
    public List<Dto> getDtoListOfRootNodes() {
        List<Long> idList = getGenericClosureService().findNodesWithOneParent(getEntityClass(), getEntityClosureClass())
                .stream()
                .map(Entity::getId)
                .toList();
        return getBaseService().getDtosFromIdList(idList);
    }

    @Override
    public GraphDto<Dto> getGraphByRootId(Long id) {
//        Optional<Entity> byId = getBaseService().getRepository().findById(id);
        List<Long> descendants = getGenericClosureService().findDescendantsOf(getEntityClass(), getEntityClosureClass(), id);
        if (descendants.isEmpty()) return null;
//        Entity entity = byId.get();
//        return getGraphDtoBuilder().getGraphFromRoot(entity);
        List<Entity> entitiesByIdList = getBaseService().getEntitiesByIdList(descendants);
        Set<Long> includedNodeIdSet = new HashSet<>(descendants);
        Set<EntityClosure> entityClosures = entitiesByIdList.stream().map(Entity::getClosuresAsChild)
                .flatMap(Collection::stream)
                .filter(closure -> includedNodeIdSet.contains(closure.getParent().getId()))
                .collect(Collectors.toSet());
        return getGraphDtoBuilder().getGraphDto(entityClosures, new HashSet<>(entitiesByIdList));
    }

    protected abstract Class<Entity> getEntityClass();

    protected abstract Class<EntityClosure> getEntityClosureClass();

    protected abstract GenericClosureService<Entity, EntityClosure> getGenericClosureService();

    abstract protected AbstractBaseService<Entity, Dto> getBaseService();

    protected GraphDtoBuilder<Entity, EntityClosure, Dto> getGraphDtoBuilder() {
        return new GraphDtoBuilder<>();
    }

    ;

    @Override
    @Transactional
    public GraphDto<Dto> getEntitiesWithDepthCondition(Long parentTypeId, @Nullable Integer depth, String depthOp) {
        Optional<Entity> byId = getBaseService().getRepository().findById(parentTypeId);
        if (byId.isEmpty()) throw new EntityNotFoundException();
        Entity entity = byId.get();
        Stream<EntityClosure> closureStream;
        GraphDtoBuilder<Entity, EntityClosure, Dto> graphDtoBuilder = getGraphDtoBuilder();
        if (depth == null) {
            closureStream = entity.getClosuresAsParent().stream();
        } else {
            closureStream = graphDtoBuilder.getClosureStream(entity, depth, depthOp);
        }
        List<Entity> list = closureStream.map(EntityClosure::getChild).toList();
        return graphDtoBuilder.getExhaustiveGraphDto(list);
    }

    ;

    @Override
    public GraphDto<Dto> getGraph(List<Long> idList) {
        List<Entity> allById = getBaseService().getRepository().findAllById(idList);
        return getGraphDtoFromEntityList(allById);
    }

    protected GraphDtoUpdater<Entity, EntityClosure, Dto> getGraphDtoUpdater() {
        JpaRepository<Entity, Long> repository = getBaseService().getRepository();
        Function<List<Dto>, Map<Dto, Entity>> dtoToNewEntityMapFunction =
                (List<Dto> dtoList) -> getBatchingService().createEntities(dtoList);
        Function<List<Dto>, List<Entity>> dtoToUpdatedEntityMapFunction =
                (List<Dto> dtoList) -> getBatchingService().updateEntities(dtoList);

        return new GraphDtoUpdater<>(getClosureRepository(), repository, dtoToNewEntityMapFunction, dtoToUpdatedEntityMapFunction);
    }

    @Override
    @Transactional
    public Long cloneSubTree(Long rootId) {
        SubGraphCloner<Entity, EntityClosure> subGraphCloner = new SubGraphCloner<>(
                this::createAndSaveBlankNodes,
                getBaseService()::copyFromFirstToSecond
        );
        List<Long> descendantsIncludingSelf = getGenericClosureService().findDescendantsOf(getEntityClass(), getEntityClosureClass(), rootId);
        List<Entity> sourceNodes = getBaseService().getEntitiesByIdList(descendantsIncludingSelf);
        Integer indexOfRoot = null;
        for (int i = 0; i < sourceNodes.size(); i++) {
            if (sourceNodes.get(i).getId().equals(rootId)){
                indexOfRoot = i;
            }
        }
        if (indexOfRoot == null){
            throw new IllegalStateException("Index of root not matched to source node list.");
        }
        List<Entity> clonedNodes = subGraphCloner.cloneNodes(sourceNodes);
        return clonedNodes.get(indexOfRoot).getId();
    }

    abstract protected AbstractBatchService<Entity, Dto> getBatchingService();

    abstract protected List<Entity> createAndSaveBlankNodes(Integer nodeCount);

    abstract protected JpaRepository<EntityClosure, Long> getClosureRepository();

}
