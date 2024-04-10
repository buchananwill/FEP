package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Closures.Closure;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import com.futuredyme.ServiceLayers.Services.Utils.GraphDtoBuilder;
import com.futuredyme.ServiceLayers.Services.Utils.GraphDtoUpdater;
import com.futuredyme.ServiceLayers.Services.Utils.MappingFunctions;
import jakarta.persistence.EntityNotFoundException;
import org.jetbrains.annotations.Nullable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

public abstract class AbstractGraphService<Entity extends SelfSerializing<Entity, Dto, Long> & ClosureNode<Entity, EntityClosure>,
        Dto extends DtoWrapper<Entity, Dto, Long>,
        EntityClosure extends Closure<Entity, EntityClosure>> implements GraphService<Entity, Dto, EntityClosure> {

    @Override
    public GraphDto<Dto> getGraphByRootId(Long id) {
        Optional<Entity> byId = getBaseService().getRepository().findById(id);
        if (byId.isEmpty()) return null;
        Entity entity = byId.get();
        return getGraphDtoBuilder().getGraphFromRoot(entity);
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

    abstract protected AbstractBaseService<Entity, Dto, Long> getBaseService();

    protected GraphDtoBuilder<Entity, EntityClosure, Dto> getGraphDtoBuilder() {
        return new GraphDtoBuilder<>();
    }

    abstract protected AbstractBatchService<Entity, Dto, Long> getBatchingService();

    ;

    @Transactional
    @Override
    public GraphDto<Dto> putGraphDto(GraphDtoPutRequestBody<Dto> graphDtoPutRequestBody) {
        return getGraphDtoUpdater().putGraphDto(graphDtoPutRequestBody);
    }

    ;

    protected GraphDtoUpdater<Entity, EntityClosure, Dto> getGraphDtoUpdater() {
        JpaRepository<Entity, Long> repository = getBaseService().getRepository();
        Function<List<Dto>, Map<Long, Entity>> dtoToNewEntityMapFunction =
                (List<Dto> dtoList) -> {
                    List<Entity> entities = getBatchingService().createAndSaveEntities(dtoList);
                    return MappingFunctions.mapIdsToEntities(entities);
                };
        Function<List<Dto>, List<Entity>> dtoToUpdatedEntityMapFunction =
                (List<Dto> dtoList) -> getBatchingService().updateEntities(dtoList);

        return new GraphDtoUpdater<>(getClosureRepository(), repository, dtoToNewEntityMapFunction, dtoToUpdatedEntityMapFunction);
    }

    abstract protected JpaRepository<EntityClosure, Long> getClosureRepository();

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

    @Override
    public GraphDto<Dto> getGraph(List<Long> idList) {
        List<Entity> allById = getBaseService().getRepository().findAllById(idList);
        return getGraphDtoFromEntityList(allById);
    }

}
