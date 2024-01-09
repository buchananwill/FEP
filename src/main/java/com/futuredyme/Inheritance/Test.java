package com.futuredyme.Inheritance;

import com.futuredyme.Sandbox.Utils;
import com.futuredyme.ServiceLayers.Beans.HibernateDataInitConfig;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

public class Test {
    private final SessionFactory sessionFactory = new HibernateDataInitConfig().sessionFactory();

    private final String toppings = "Mushroom, Comte, Tomato, Pepper, Aubergine, Mackerel, Broccoli";

    public static void main(String[] args) {
        Test test = new Test();
        test.run();
    }

    private void run() {
        Random random = new Random();
        List<String> toppings = Utils.stringCsvToList(this.toppings);
        List<SubEntityWithString> toppingsEntityList = toppings.stream().map(SubEntityWithString::new).toList();
        List<SubEntityWithDouble> toppingPrices = Stream.generate(() -> random.nextDouble(0.1, 1)).limit(7).map(SubEntityWithDouble::new).toList();
        List<ReferencingEntityString> toppingReferences = new ArrayList<>();
        List<ReferencingEntityDouble> priceReferences = new ArrayList<>();
        List<ReferencingEitherSubEntity> priceOrTopping = new ArrayList<>();
        List<ReferencingEachSubEntity> priceAndTopping = new ArrayList<>();
        for (int i = 0; i < random.nextInt(5, 10); i++) {
            toppingReferences.add(new ReferencingEntityString(toppingsEntityList.get(random.nextInt(0, toppings.size()))));
            priceReferences.add(new ReferencingEntityDouble(toppingPrices.get(random.nextInt(0, toppings.size()))));
            int anInt = random.nextInt();
            SuperEntity superEntity = anInt > 0 ?
                    toppingsEntityList.get(random.nextInt(0, toppings.size())) :
                    toppingPrices.get(random.nextInt(0, toppings.size()));
            priceOrTopping.add(new ReferencingEitherSubEntity(superEntity));
        }
        for (int i = 0; i < 7; i++) {
            priceAndTopping.add(new ReferencingEachSubEntity(toppingsEntityList.get(i), toppingPrices.get(i)));
        }

        List<ReferencingSuperEntity> allReferences = new ArrayList<>();
        allReferences.addAll(toppingReferences);
        allReferences.addAll(priceReferences);
        allReferences.addAll(priceOrTopping);
        allReferences.addAll(priceAndTopping);

        List<NestedEntity> nestedEntities = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            int firstNestingIndex = random.nextInt(7);
            int secondNestingIndex = random.nextInt(7);
            ReferencingEachSubEntity referencingEachSubEntity1 = priceAndTopping.get(firstNestingIndex);
            ReferencingEachSubEntity referencingEachSubEntity2 = priceAndTopping.get(secondNestingIndex);

            NestedEntity nestedEntity = new NestedEntity(referencingEachSubEntity1, referencingEachSubEntity2);
            nestedEntities.add(nestedEntity);

        }

        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            allReferences.forEach(session::persist);
            nestedEntities.forEach(session::persist);
            session.flush();
        } catch (Exception e) {
            System.out.println(e);
        }
    }




}
