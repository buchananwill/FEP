package com.futuredyme.Dto.Generic.Graph;

import java.util.List;

public record GraphDto<T>(
        List<DataNode<T>> nodes,
        List<ClosureDto> closureDtos
) {
}
