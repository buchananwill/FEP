package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Data.Generic.CarouselScheduling.CarouselOrder;
import com.futuredyme.Data.Generic.CarouselScheduling.CarouselOrderItem;
import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.Data.Generic.Physical.Product.*;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Database.Repositories.CarouselOrderItemRepository;
import com.futuredyme.Utils.CartesianProduct;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.ServiceLayers.Controllers.Generic.PartyController.UPDATE_ACADEMIC;

@Service
public class GenerateOptionCorrelationMap {

    public static final String CURRICULUM_AS_PRODUCT = "Curriculum as Product";
    private final CarouselOrderItemRepository carouselOrderItemRepository;
    private final ProductRepository productRepository;
    private final ProductClosureRepository productClosureRepository;

    public GenerateOptionCorrelationMap(CarouselOrderItemRepository carouselOrderItemRepository,
                                        ProductRepository productRepository,
                                        ProductClosureRepository productClosureRepository) {
        this.carouselOrderItemRepository = carouselOrderItemRepository;
        this.productRepository = productRepository;
        this.productClosureRepository = productClosureRepository;
    }

    @Transactional
        public void createOptionsAsOrganizationsMap() {
        ProductType organizationType = new ProductType(CURRICULUM_AS_PRODUCT);
        List<CarouselOrderItem> carouselOrderItems = carouselOrderItemRepository.findByWorkProjectSeriesSchema_WorkTaskType_KnowledgeLevel_LevelOrdinal(12);
        Map<WorkProjectSeriesSchema, List<CarouselOrderItem>> schemasToOrdersMap = carouselOrderItems.stream().collect(Collectors.groupingBy(CarouselOrderItem::getWorkProjectSeriesSchema));
        Map<WorkProjectSeriesSchema, Product> schemaToProduct = schemasToOrdersMap.keySet().stream().collect(Collectors.toMap(
                Function.identity(),
                schema -> new Product(schema.getName().substring(9,Math.min(45, schema.getName().length())), organizationType)
        ));
        for (Map.Entry<WorkProjectSeriesSchema, Product> workProjectSeriesSchemaProductEntry : schemaToProduct.entrySet()) {
            List<CarouselOrderItem> carouselOrderItems1 = schemasToOrdersMap.get(workProjectSeriesSchemaProductEntry.getKey());
            Product value = workProjectSeriesSchemaProductEntry.getValue();
            int size = carouselOrderItems1.size();
            value.setQuantityInStock(size);
            value.getClosuresAsChild().get(0).setWeighting((float) size);
        }
        productRepository.saveAll(schemaToProduct.values());
        HashMap<Product, WorkProjectSeriesSchema> productWorkProjectSeriesSchemaHashMap = new HashMap<>();
        schemaToProduct.forEach((key, value) -> productWorkProjectSeriesSchemaHashMap.put(value, key));
        Map<CarouselOrder, List<CarouselOrderItem>> orderToItemsMap = carouselOrderItems.stream().collect(Collectors.groupingBy(CarouselOrderItem::getCarouselOrder));
        Map<Product, HashSet<WorkProjectSeriesSchema>> productToSchemaDiversityMap = schemaToProduct.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getValue,
                entry -> {
                    HashSet<WorkProjectSeriesSchema> workProjectSeriesSchemas = new HashSet<>();
                    WorkProjectSeriesSchema key = entry.getKey();
                    List<CarouselOrderItem> carouselOrderItemsForThisSchema = schemasToOrdersMap.get(key);
                    carouselOrderItemsForThisSchema.stream().map(CarouselOrderItem::getCarouselOrder)
                            .distinct()
                            .map(CarouselOrder::getOrderItems)
                            .flatMap(List::stream)
                            .map(CarouselOrderItem::getWorkProjectSeriesSchema)
                            .forEach(workProjectSeriesSchemas::add);
                    return workProjectSeriesSchemas;
                }
        ));

        Comparator<Product> numberOfOrderComparator = (prod1, prod2) -> {
            if (prod1.equals(prod2)) return 0;
            int i = prod2.getQuantityInStock() - prod1.getQuantityInStock();
            if (i != 0) return i;
            Optional<ProductClosure> optionalProductClosure = prod1.getClosuresAsParent().stream().filter(c -> c.getChild().equals(prod2)).findFirst();
            if (optionalProductClosure.isPresent()) return -1;
            HashSet<WorkProjectSeriesSchema> workProjectSeriesSchemas = productToSchemaDiversityMap.get(prod1);
            HashSet<WorkProjectSeriesSchema> workProjectSeriesSchemas1 = productToSchemaDiversityMap.get(prod2);
            int sizeOfDiversityComparison = workProjectSeriesSchemas1.size() - workProjectSeriesSchemas.size();
            if (sizeOfDiversityComparison != 0 ) return sizeOfDiversityComparison;
            return -1;
        };
        Map<Product, HashMap<Product, ProductClosure>> productProductClosureMap = schemaToProduct.values().stream().collect(Collectors.toMap(
                Function.identity(),
                product -> new HashMap<>()
        ));
        List<Product> products = new ArrayList<>(schemaToProduct.values());

        for (CarouselOrder carouselOrder : orderToItemsMap.keySet()) {
            Set<WorkProjectSeriesSchema> collect = orderToItemsMap.get(carouselOrder).stream().map(CarouselOrderItem::getWorkProjectSeriesSchema).collect(Collectors.toSet());
            CartesianProduct<Product> productCartesianProduct = new CartesianProduct<>(List.of(products, products));
            while (productCartesianProduct.hasNextList()) {
                List<Product> nextList = productCartesianProduct.getNextList();
                HashSet<WorkProjectSeriesSchema> workProjectSeriesSchemas1 = productToSchemaDiversityMap.get(nextList.get(0));
                HashSet<WorkProjectSeriesSchema> workProjectSeriesSchemas2 = productToSchemaDiversityMap.get(nextList.get(1));
                if (workProjectSeriesSchemas2 == null || workProjectSeriesSchemas1 == null) continue;
                WorkProjectSeriesSchema schema1 = productWorkProjectSeriesSchemaHashMap.get(nextList.get(0));
                if (!workProjectSeriesSchemas2.contains(schema1)) continue;
                nextList.sort(numberOfOrderComparator);
                Product product1 = nextList.get(0);
                Product product2 = nextList.get(1);
                HashSet<WorkProjectSeriesSchema> workProjectSeriesSchemas = productToSchemaDiversityMap.get(product1);
                WorkProjectSeriesSchema schemaOf2 = productWorkProjectSeriesSchemaHashMap.get(product2);
                WorkProjectSeriesSchema schemaOf1 = productWorkProjectSeriesSchemaHashMap.get(product1);
                if (workProjectSeriesSchemas == null || !workProjectSeriesSchemas.contains(schemaOf2)) continue;
                if (!product1.equals(product2)) {
                    if (productProductClosureMap.get(product1).get(product2) != null){
                        productProductClosureMap.get(product1).computeIfPresent(product2, (k, v) -> {
                            if (collect.contains(schemaOf1) && collect.contains(schemaOf2)) {
                                v.setWeighting(v.getWeighting() + 1F);
                            }
                                return v;
                        });
                    } else {
                        product2.attachToParent(product1);
                        for (ProductClosure productClosure : product2.getClosuresAsChild()) {
                            if (productClosure.getParent().equals(product1)) {
                                productProductClosureMap.get(product1).put(product2, productClosure);
                            }
                        }
                    }
                }
            }
        }
        List<ProductClosure> allClosures = new ArrayList<>();
        Set<ProductClosure> uniqueValues = new HashSet<>();
        for (Product product : products) {
            List<ProductClosure> closures = product.getAllClosures();
            for (ProductClosure productClosure : closures) {
                if (productClosure != null) {
                    if (uniqueValues.add(productClosure)) {
                        allClosures.add(productClosure);
                    }
                }
            }
        }

        productClosureRepository.saveAllAndFlush(allClosures);

    }
    
}
