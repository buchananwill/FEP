package com.futuredyme.Sandbox.GeneratorsV2;

import com.futuredyme.Dto.Generic.Primary.PersonDto;
import com.futuredyme.Dto.Generic.Secondary.AssetDto;
import com.futuredyme.Dto.Generic.Types.AssetTypeDto;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Asset.AssetType;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetTypeService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Person.PersonService;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Supplier;

import static com.futuredyme.ServiceLayers.Utils.MappingFunctions.TRANSIENT_ID_OFFSET;

@Component
public class AssetGenerator implements Function<AssetTypeDto, Supplier<Asset>> {

    private final AssetService assetService;

    private final AssetTypeService assetTypeService;

    private final AtomicInteger creationCounter = new AtomicInteger(0);

    public AssetGenerator(AssetService assetService, AssetTypeService assetTypeService) {
        this.assetService = assetService;
        this.assetTypeService = assetTypeService;
    }

    @Override
    public Supplier<Asset> apply(AssetTypeDto typeDto) {
        AssetType assetType = assetTypeService.getOrCreateEntity(typeDto);
        return () -> {
            AssetDto assetDto = new Asset(String.format("%s %d", assetType.getName(), creationCounter.getAndIncrement()), assetType).convertToDto();
            return assetService.getOrCreateEntity(assetDto);
        };
    }
}
