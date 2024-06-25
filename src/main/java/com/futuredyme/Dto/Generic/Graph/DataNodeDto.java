package com.futuredyme.Dto.Generic.Graph;

import com.futuredyme.Entities.Interfaces.Identifiable;

import java.util.Objects;

public class DataNodeDto<T extends Identifiable<?>> {
    private final T data;
    private final Long id;
    private final Integer distanceFromRoot;

    public DataNodeDto(
            T data,
            Long id,
            Integer distanceFromRoot
    ) {
        this.data = data;
        this.id = id;
        this.distanceFromRoot = distanceFromRoot;
    }

    public T data() {
        return data;
    }

    public Long id() {
        return id;
    }

    public Integer distanceFromRoot() {
        return distanceFromRoot;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (DataNodeDto<?>) obj;
        return Objects.equals(this.data, that.data) &&
                Objects.equals(this.id, that.id) &&
                Objects.equals(this.distanceFromRoot, that.distanceFromRoot);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data, id, distanceFromRoot);
    }

    @Override
    public String toString() {
        return "DataNodeDto[" +
                "data=" + data + ", " +
                "id=" + id + ", " +
                "distanceFromRoot=" + distanceFromRoot + ']';
    }


}
