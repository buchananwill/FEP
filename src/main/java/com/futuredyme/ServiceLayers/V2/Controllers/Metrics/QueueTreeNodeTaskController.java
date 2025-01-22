package com.futuredyme.ServiceLayers.V2.Controllers.Metrics;

import com.futuredyme.Dto.QueueTreeNodeTaskDto;
import com.futuredyme.Dto.mapping.QueueTreeNodeTaskMapper;
import com.futuredyme.ServiceLayers.Repositories.QueueTreeNodeTaskRepository;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/queue-tree-node-task")
public class QueueTreeNodeTaskController {

    private final QueueTreeNodeTaskRepository queueTreeNodeTaskRepository;
    private final QueueTreeNodeTaskMapper queueTreeNodeTaskMapper;

    public QueueTreeNodeTaskController(QueueTreeNodeTaskRepository queueTreeNodeTaskRepository,
                                       QueueTreeNodeTaskMapper queueTreeNodeTaskMapper) {
        this.queueTreeNodeTaskRepository = queueTreeNodeTaskRepository;
        this.queueTreeNodeTaskMapper = queueTreeNodeTaskMapper;
    }

    @GetMapping
    public ResponseEntity<List<QueueTreeNodeTaskDto>> getQueueTreeNodeTasks(@RequestParam Long queueTreeNodeId) {
        List<QueueTreeNodeTaskDto> queueTreeNodeTaskDtos = queueTreeNodeTaskRepository.findByQueueTreeNode_Id(queueTreeNodeId).stream().map(queueTreeNodeTaskMapper::toDto).toList();
        return ResponseEntity.ok(queueTreeNodeTaskDtos);
    }
}
