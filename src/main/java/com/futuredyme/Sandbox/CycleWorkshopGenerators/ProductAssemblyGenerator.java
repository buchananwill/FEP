package com.futuredyme.Sandbox.CycleWorkshopGenerators;

import com.futuredyme.Data.Generic.Physical.Component.Component;
import com.futuredyme.Data.Generic.Physical.Component.ComponentType;
import com.futuredyme.Data.Generic.Physical.Product.*;
import com.futuredyme.Data.Generic.Physical.Product.Component.*;
import com.futuredyme.Data.Generic.Physical.State.Transformation;
import com.futuredyme.Poi.Xssf.XssfReadWrite;
import org.hibernate.Session;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;


import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;

@org.springframework.stereotype.Component
@Profile("init")
public class ProductAssemblyGenerator implements Consumer<Session> {

    private static String workbookPath = "D:\\Coding\\FEP\\Other Resources\\Book1.xlsx";

    private final Logger logger = LoggerFactory.getLogger(ProductAssemblyGenerator.class);

    private XssfReadWrite workbookReader;
    private Map<String, ProductComponentState> stringProductComponentStateMap;

    public static ProductAssemblyGenerator getInstance() {
        return new ProductAssemblyGenerator();
    }

    public ProductAssemblyGenerator() {

    }

    @Override
    public void accept(Session session) {
        try {
            workbookReader = XssfReadWrite.openWorkBook(workbookPath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        stringProductComponentStateMap = new HashMap<>();
        List<List<String>> allRowsAsStrings = workbookReader.getAllRowsAsStrings(0);
        int size = allRowsAsStrings.size();
        Map<String, ComponentType> typeMap = new HashMap<>();
        Map<String, com.futuredyme.Data.Generic.Physical.Component.Component> componentMap = new HashMap<>();
        Map<String, ProductComponent> productComponentMap = new HashMap<>();
        List<String> productComponentNameList = new ArrayList<>();
        ProductType bicycleType = new ProductType(WorkshopConstants.BICYCLE);
        Product product = new Product(WorkshopConstants.BICYCLE, bicycleType);
        List<ProductComponentAttachment> closureList = new ArrayList<>();
        session.persist(product);
        for (int i = 1; i < size; i++) {
            String s = allRowsAsStrings.get(i).get(0);
            typeMap.put(s, new ComponentType(s));
        }
        typeMap.values().forEach(session::persist);
        for (int i = 1; i < size; i++) {

            String s = allRowsAsStrings.get(i).get(0);
            String name = allRowsAsStrings.get(i).get(1);

            Component component = componentMap.computeIfAbsent(s, k -> new com.futuredyme.Data.Generic.Physical.Component.Component(s, typeMap.get(s)));
            ProductComponent productComponent = new ProductComponent(product, component);
            String pCompName = name == null || name.isEmpty() ? s : s + ":" + name;
            productComponent.setName(pCompName);

            productComponentMap.put(pCompName, productComponent);
            productComponentNameList.add(pCompName);
        }
        componentMap.values().forEach(session::persist);
        productComponentMap.values().forEach(session::persist);

        for (int i = 1; i < size; i++) {

            String productComponentName = productComponentNameList.get(i-1);
            String attachedToString = allRowsAsStrings.get(i).get(2);
            Integer totalDetachTime = null;
            Integer totalAttachTime = null;

            try {
                totalDetachTime = Integer.parseInt(allRowsAsStrings.get(i).get(4));
            } catch (NumberFormatException nfe) {
                logger.warn(nfe.getMessage());
            }
            try {
                totalAttachTime = Integer.parseInt(allRowsAsStrings.get(i).get(8));
            } catch (NumberFormatException nfe) {
                logger.warn(nfe.getMessage());
            }

            if (attachedToString == null || attachedToString.isEmpty()) continue;
            List<String> attachmentList = getList(attachedToString);
            float weighting = 1F;
            int detachTimePerAttachment = totalDetachTime != null ?
                    totalDetachTime * 60_000 / attachmentList.size() : 0;
            int attachTimePerAttachment = totalAttachTime != null ?
                    totalAttachTime * 60_000 / attachmentList.size() : 0;
            ProductComponent child = productComponentMap.get(productComponentName);

            for (String prodCompName : attachmentList) {
                ProductComponent parent = productComponentMap.get(prodCompName);
                Float nextWeighting = weighting;
                child.attachToParent(parent);
                child.getClosuresAsChild().stream().filter(c -> c.getParent().equals(parent)).findFirst()
                        .ifPresent(a -> a.getAttachmentProperties()
                                .setWeighting(nextWeighting)
                                .setTimeToDetachMs(detachTimePerAttachment)
                                .setTimeToAttachMs(attachTimePerAttachment)
                        );
                weighting = weighting / 2;
            }



            child.getAllClosures().forEach(session::persist);


        }

        for (int i = 1; i < size; i++) {
            String productComponentName = productComponentNameList.get(i-1);
            String dependencyStrings = allRowsAsStrings.get(i).get(3);
            if (dependencyStrings != null && !dependencyStrings.isEmpty()) {
                ProductComponent child = productComponentMap.get(productComponentName);
                List<String> dependencyList = getList(dependencyStrings);
                List<ProductComponentAttachment> childDirectAttachments = getDirectAttachments(child);
                for (ProductComponentAttachment productComponentAttachment : childDirectAttachments) {
                    ProductComponentState productComponentState = getProductComponentState(productComponentAttachment);
                    for (String productComponentDependencyName : dependencyList) {
                        ProductComponent productComponent = productComponentMap.get(productComponentDependencyName);
                        if (productComponent == null) throw new IllegalArgumentException(String.format("Spreadsheet input error! Could not find this component: %s", productComponentDependencyName));
                        List<ProductComponentAttachment> directAttachments = getDirectAttachments(productComponent);
                        for (ProductComponentAttachment directAttachment : directAttachments) {
                            ProductComponentState productComponentStateDependency = getProductComponentState(directAttachment);
                            productComponentState.attachToParent(productComponentStateDependency);
                        }
                    }
                }
            }

        }
                for (ProductComponentState pcState : stringProductComponentStateMap.values()) {
                    session.persist(pcState);
                }

        session.persist(product);

        session.flush();

    }

    @NotNull
    private ProductComponentState getProductComponentState(ProductComponentAttachment productComponentAttachment) {
        String attachStateDescription = createAttachStateDescription(productComponentAttachment);
        return stringProductComponentStateMap.computeIfAbsent(attachStateDescription, k -> new ProductComponentState(new Transformation(true), productComponentAttachment.getChild(), productComponentAttachment.getParent(), attachStateDescription));
    }

    public static String createAttachStateDescription(ProductComponentAttachment productComponentAttachment) {
        return String.format("%s --attachedTo--> %s", productComponentAttachment.getChild().getName(), productComponentAttachment.getParent().getName());
    }

    @NotNull
    private static List<ProductComponentAttachment> getDirectAttachments(ProductComponent child) {
        return child.getClosuresAsChild().stream().filter(c -> c.getDepth() == 1).toList();
    }

    @NotNull
    private static List<String> getList(String csvString) {
        return Arrays.stream(csvString.split(",")).map(String::trim).toList();
    }
}
