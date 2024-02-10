package com.futuredyme.Sandbox.CycleWorkshopGenerators;

import com.futuredyme.Data.Generic.MetaData.Relationships.GraphType;
import com.futuredyme.Data.Generic.Physical.Component.ComponentType;
import com.futuredyme.Data.Generic.Physical.Product.*;
import com.futuredyme.Poi.Xssf.XssfReadWrite;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.hibernate.Session;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Component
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
        GraphType attachmentGraphType = new GraphType("Attachment Graph");
        GraphType sequenceGraph = new GraphType("Sequence Graph");

        List<List<String>> allRowsAsStrings = workbookReader.getAllRowsAsStrings(0);
        int size = allRowsAsStrings.size();
        Map<String, ComponentType> typeMap = new HashMap<>();
        Map<String, com.futuredyme.Data.Generic.Physical.Component.Component> componentMap = new HashMap<>();
        Map<String, ProductComponent> productComponentMap = new HashMap<>();
        ProductType bicycleType = new ProductType(WorkshopConstants.BICYCLE);
        Product product = new Product(WorkshopConstants.BICYCLE, bicycleType, attachmentGraphType);
        ProductComponentGraph attachmentGraphInstance = product.getAttachmentGraph();
        List<ProductComponentClosure> closureList = new ArrayList<>();
        session.persist(product);
        for (int i = 1; i < size; i++) {
            String s = allRowsAsStrings.get(i).get(0);
            typeMap.put(s, new ComponentType(s));
        }
        typeMap.values().forEach(session::persist);
        for (int i = 1; i < size; i++) {
            String s = allRowsAsStrings.get(i).get(1);
            componentMap.put(s, new com.futuredyme.Data.Generic.Physical.Component.Component(s, typeMap.get(s)));
            ProductComponent productComponent = new ProductComponent(product, componentMap.get(s));
            productComponentMap.put(s, productComponent);
        }
        componentMap.values().forEach(session::persist);
        productComponentMap.values().forEach(session::persist);

        for (int i = 1; i < size; i++) {

            String productComponentString = allRowsAsStrings.get(i).get(1);
            String attachedToString = allRowsAsStrings.get(i).get(2);
            if (attachedToString == null || attachedToString.isEmpty()) continue;
            ProductComponent child = productComponentMap.get(productComponentString);
            ProductComponent parent = productComponentMap.get(attachedToString);
            child.attachToParent(parent, attachmentGraphInstance);
        }

        session.persist(product);

        session.flush();

    }
}
