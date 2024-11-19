package org.javatozod;

import java.util.Set;

public class Templates {
     public static final String SELECTIVE_LISTENERS_HEADER = """
        
        export function useForceAttributeListeners(uniqueGraphName: string){
        """;
     public static final String SELECTIVE_LISTENER_TEMPLATE = """
      const { currentState: %s } = useSelectiveContextListenerNumber(
                    `${uniqueGraphName}-%s`,
        `${uniqueGraphName}-%s-listener`,
        100
      );
      """;

     public static final String SELECTIVE_LISTENERS_FOOTER = """       
            return { %s }
        }
        """;

     public static final String IMPORT_SELECTIVE_LISTENERS = """
            import {
                       useSelectiveContextListenerNumber
                     } from '../../selective-context/components/typed/selective-context-manager-number';
             import { useNormalizeForceRange } from '../../graphing/components/force-attributes-meta-data';
             """;

     public static final String SELECTIVE_DISPATCH_INIT = """
               const { currentState, dispatchUpdate } = useSelectiveContextDispatchNumber(
                 uniqueKey,
                 initialValue,
                 listenerKey
               );
             """;
     public static final Set<String> NORMALIZATION_EXCEPTIONS = Set.of(
             "manyBodyStrength",
             "linkDistance", "manyBodyMaxDistance", "manyBodyMinDistance"
     );

     public static final String NORMALIZED_VARIABLE_NAME = "%sNormalized";

     public static final String NORMALIZATION_FUNCTION_CALL = "const %s = useNormalizeForceRange(%s%s); \n";

     public static final String REF_VARIABLE_NAME_TEMPLATE = "%sRef";

     public static final String REF_GENERATOR_TEMPLATE = """
             const %s = useRef(%s); \n""";

     public static final String IMPORT_USE_REF = "import { useRef } from 'react'; \n";

     public static String getNormalizedVariableName(String variable) {
          return String.format(NORMALIZED_VARIABLE_NAME, variable);
     }
     public static String getNormalizedVariableFunctionCall(String variable, String normalizedVariableName) {
          String thirdVariable = NORMALIZATION_EXCEPTIONS.contains(variable) ? ", '" + variable + "'" : "";
          return  String.format(NORMALIZATION_FUNCTION_CALL, normalizedVariableName, variable, thirdVariable);
     }

     public static String getRefVariableName(String variableName) {
          return String.format(REF_VARIABLE_NAME_TEMPLATE, variableName);
     }

     public static String getRefGenerator(String refVariableName, String normalizedVariableName) {
          return String.format(REF_GENERATOR_TEMPLATE, refVariableName, normalizedVariableName);
     }


}
