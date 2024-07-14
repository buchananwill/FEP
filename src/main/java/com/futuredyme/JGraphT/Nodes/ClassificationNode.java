package com.futuredyme.JGraphT.Nodes;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Scheduling.DataAnalysis.BandwidthClassification;

public interface ClassificationNode<T extends LongIdentifiable,U extends LongIdentifiable,V> extends BiPartiteNode<BandwidthClassification<T,U,V>, BandwidthClassification<U,T,V>> {}