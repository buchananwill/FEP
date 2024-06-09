package com.futuredyme.ServiceLayers.Utils.DataViz;

import com.futuredyme.Algorithms.HungarianAuction.Combinatorials.IterativeNumericalCombinatorial;
import com.futuredyme.DataStructures.BiMap;
import com.futuredyme.DataStructures.HashBiMap;
import com.futuredyme.EducationScheduling.Carousel.Matrix.CarouselElement;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class CoAppearanceTupleMapper<MonoData> {

    private final BiMap<MonoData, MonoData, AtomicInteger> coAppearanceCountMap = new HashBiMap<>();
    
    private final Set<Set<MonoData>> dataSet;

    public CoAppearanceTupleMapper(Set<Set<MonoData>> dataSet) {
        this.dataSet = dataSet;
    }

    public BiMap<MonoData, MonoData, AtomicInteger> getCoAppearanceCountMap() {
        if (coAppearanceCountMap.isReallyEmpty()) {
            for (Set<MonoData> dataSet : dataSet) {
                List<MonoData> dataList = new ArrayList<>(dataSet);
                IterativeNumericalCombinatorial iterativeNumericalCombinatorial = new IterativeNumericalCombinatorial(dataList.size(), 2);
                while (iterativeNumericalCombinatorial.hasNext()) {
                    int[] next = iterativeNumericalCombinatorial.getNext();
                    MonoData dataInstanceA = dataList.get(next[0]);
                    MonoData dataInstanceB = dataList.get(next[1]);
                    coAppearanceCountMap.computeIfAbsent(dataInstanceA, dataInstanceB, key -> new AtomicInteger(0)).incrementAndGet();
                    coAppearanceCountMap.computeIfAbsent(dataInstanceB, dataInstanceA, key -> new AtomicInteger(0)).incrementAndGet();
                }
            }
        }
        return coAppearanceCountMap;
    }
}
