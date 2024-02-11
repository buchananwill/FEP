package com.futuredyme.Sandbox.CycleWorkshopGenerators;

import com.futuredyme.Data.Generic.Physical.Component.Component;
import com.futuredyme.Data.Generic.Physical.Component.ComponentType;
import com.futuredyme.Data.Generic.Physical.Product.*;
import com.futuredyme.Poi.Xssf.XssfReadWrite;
import org.hibernate.Session;
import org.springframework.context.annotation.Profile;


import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;

@org.springframework.stereotype.Component
@Profile("init")
public class ProductAssemblyGenerator implements Consumer<Session> {

    private static String workbookPath = "D:\\Coding\\FEP\\Other Resources\\Book1.xlsx";

    private XssfReadWrite workbookReader;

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
            if (attachedToString == null || attachedToString.isEmpty()) continue;
            List<String> attachmentList = Arrays.stream(attachedToString.split(",")).map(String::trim).toList();
            float weighting = 1F;

            for (String prodCompName : attachmentList) {
            ProductComponent child = productComponentMap.get(productComponentName);
                Float nextWeighting = weighting;
                ProductComponent parent = productComponentMap.get(prodCompName);
                child.attachToParent(parent);
                child.getClosuresAsChild().stream().filter(c -> c.getParent().equals(parent)).findFirst().ifPresent(a -> a.getAttachmentProperties().setWeighting(nextWeighting));
                weighting = weighting / 2;
            }
        }

        session.persist(product);

        session.flush();

    }
}
