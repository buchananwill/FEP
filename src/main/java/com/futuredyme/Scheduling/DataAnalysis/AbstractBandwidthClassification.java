package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Dto.DataSummaries.ClassificationDto;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Groups together all the instances of T that have exactly matching set of instances of U suitable to perform the given V. <br>
 * Equals and HashCode depend on ONLY the <strong>set of T elements</strong> classified as matching, and the <strong>classification reference</strong>.
 * */
public abstract class AbstractBandwidthClassification<T,U,V> implements BandwidthClassification<T, U, V> {

    @Override
    public int hashCode() {
        return Objects.hash(getSetOfT(), getClassificationReference());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AbstractBandwidthClassification<?,?, ?> that)) return false;
        return Objects.equals(getSetOfT(), that.getSetOfT()) && Objects.equals(getClassificationReference(), that.getClassificationReference());
    }


    @Override
    public int getBandwidthOfU() {
        return getSetOfU().size();
    }

    public static <Members, MembersDto, MetaType, MetaTypeDto> ClassificationDto<MembersDto, MetaTypeDto> convertToClassificationDto(BandwidthClassification<Members, ?, MetaType> classification, Function<Members, MembersDto> membersDtoFunction, MetaType metaType, Function<MetaType, MetaTypeDto> metaTypeDtoFunction, Supplier<Long> idSupplier, String type) {
        List<MembersDto> membersDtoList = classification.getSetOfT().stream().map(membersDtoFunction).toList();
        MetaTypeDto metaTypeDto = metaTypeDtoFunction.apply(metaType);
        return new ClassificationDto<>(
                classification.hashCode(),
                idSupplier.get(),
                type,
                metaTypeDto,
                membersDtoList,
                classification.getBandwidthOfU()
        );
    }

}
