package com.futuredyme.ServiceLayers.V2.FrontEndGeneration;

import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForCollections;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForBiIntersections;
import org.reflections.Reflections;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Set;

public class IntrospectionExample {

    private static final Set<String> batchControllerDerivatives = Set.of(
            AbstractCrudBatchController.class.getTypeName(),
            AbstractCrudControllerForCollections.class.getTypeName(),
            AbstractCrudControllerForBiIntersections.class.getTypeName()
    );

    public static void main(String[] args) {
//        Class<?> clazz = CarouselController.class; // Example class

        Set<Class<?>> annotatedClasses = findAnnotationsIn();
        // Access superclass type parameters

        for (String batchControllerDerivative : batchControllerDerivatives) {
            System.out.println(batchControllerDerivative);
        }

        for (Class<?> clazz : annotatedClasses){
            Type genericSuperclass = clazz.getGenericSuperclass();
            String stringGenericSuperclassName = genericSuperclass.toString();

            int indexOfAngleBracket = stringGenericSuperclassName.indexOf("<");
            String classNameWithoutParameters = stringGenericSuperclassName.substring(0, indexOfAngleBracket);

            System.out.println(genericSuperclass);
            if (!batchControllerDerivatives.contains(classNameWithoutParameters)) continue;

            // Access @RequestMapping annotation
            if (clazz.isAnnotationPresent(RequestMapping.class)) {
                RequestMapping mapping = clazz.getAnnotation(RequestMapping.class);
                // Assuming single path for simplicity
                String path = mapping.value().length > 0 ? mapping.value()[0] : "";
                System.out.println("Path: " + path);
            }

            if (genericSuperclass instanceof ParameterizedType) {
                System.out.println(genericSuperclass.getTypeName());
                Type[] actualTypeArguments = ((ParameterizedType) genericSuperclass).getActualTypeArguments();
                for (Type typeArgument : actualTypeArguments) {
                    System.out.println("Generic type: " + typeArgument.getTypeName());
                }
            }
        }
    }

    private static Set<Class<?>> findAnnotationsIn() {
        Reflections reflections = new Reflections("com.futuredyme.ServiceLayers.V2");
        return reflections.getTypesAnnotatedWith(RequestMapping.class);
    }
}
