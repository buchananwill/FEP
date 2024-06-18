package com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs;

import com.futuredyme.DataStructures.BiMap;
import com.futuredyme.DataStructures.HashBiMap;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Nodes.ReferenceNode;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultDirectedWeightedGraph;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class TaskDayWorkerRoomMaximumFlow<Task, Day, Worker, Room> {

    private final List<Task> taskList;
    private final List<ReferenceNode<Task, Day, Worker, Room>> taskReferenceNodeList = new ArrayList<>();
    private final BiMap<Task, Day, ReferenceNode<Task, Day, Worker, Room>> taskDayMap = new HashBiMap<>();
    private final List<Day> dayList;
    private final List<Worker> workerList;
    private final List<Room> roomList;
    private final ReferenceNode<Task, Day, Worker, Room> source;
    private final ReferenceNode<Task, Day, Worker, Room> sink;
    private final Supplier<ReferenceNode<Task, Day, Worker, Room>> nodeSupplier;
    private final Graph<ReferenceNode<Task, Day, Worker, Room>, DefaultWeightedEdge> referenceNodeFlowGraph;

    public TaskDayWorkerRoomMaximumFlow(List<Task> taskList, List<Day> dayList, List<Worker> workerList, List<Room> roomList, Supplier<ReferenceNode<Task, Day, Worker, Room>> nodeSupplier) {
        this.taskList = taskList;
        this.dayList = dayList;
        this.workerList = workerList;
        this.roomList = roomList;
        referenceNodeFlowGraph = new DefaultDirectedWeightedGraph<>(DefaultWeightedEdge.class);
        source = nodeSupplier.get();
        referenceNodeFlowGraph.addVertex(source);
        sink = nodeSupplier.get();
        referenceNodeFlowGraph.addVertex(sink);
        this.nodeSupplier = nodeSupplier;
    }

    public void connectSourceToTasks(Map<Task, Integer> taskObjectiveMap) {
        for (Task task : taskList) {
            Integer objectiveValue = taskObjectiveMap.get(task);
            if (objectiveValue == null) {
                taskReferenceNodeList.add(null);
                continue;
            }
            if (objectiveValue < 0) throw new IllegalArgumentException("Task objectives must be greater than zero.");
            ReferenceNode<Task, Day, Worker, Room> node = nodeSupplier.get();
            node.setReference(task);
            referenceNodeFlowGraph.addVertex(node);
            referenceNodeFlowGraph.setEdgeWeight(referenceNodeFlowGraph.addEdge(source, node), objectiveValue);
            taskReferenceNodeList.add(node);
        }
    }

    public void pipelineTasksPerDay(BiMap<Task, Day, Integer> taskPerDayLimit) {
        for (int i = 0; i < taskList.size(); i++) {
            Task task = taskList.get(i);
            ReferenceNode<Task, Day, Worker, Room> taskNode = taskReferenceNodeList.get(i);
            if (taskNode == null) continue;
            for (Day day : dayList) {
                Integer taskDayLimit = taskPerDayLimit.get(task, day);
                if (taskDayLimit == null) continue;
                ReferenceNode<Task, Day, Worker, Room> taskDayNode = nodeSupplier.get();
                taskDayNode.setReference(task);
                taskDayNode.setSecondReference(day);
                taskDayMap.put(task, day, taskDayNode);
                referenceNodeFlowGraph.addVertex(taskDayNode);
                referenceNodeFlowGraph.setEdgeWeight(referenceNodeFlowGraph.addEdge(taskNode, taskDayNode), taskDayLimit);
            }
        }
    }





}
