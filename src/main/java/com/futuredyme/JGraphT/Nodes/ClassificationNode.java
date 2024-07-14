package com.futuredyme.JGraphT.Nodes;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Scheduling.DataAnalysis.Classification;

public interface ClassificationNode<T extends LongIdentifiable,U extends LongIdentifiable,V> extends BiPartiteNode<Classification<T,U,V>, Classification<U,T,V>> {}