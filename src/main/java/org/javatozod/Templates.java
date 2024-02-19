package org.javatozod;

public class Templates {
     public static final String SELECTIVE_LISTENERS_HEADER = """
        
        export function useForceAttributeListeners(uniqueGraphName: string){
        """;
     public static final String SELECTIVE_LISTENER_TEMPLATE = """
      const { currentState: %s } = useSelectiveContextListenerNumber(
                    `${uniqueGraphName}-%s`,
        `${uniqueGraphName}-%s-listener`
      );
      """;

     public static final String SELECTIVE_LISTENERS_FOOTER = """       
            return { %s }
        }
        """;

     public static final String SELECTIVE_LISTENERS_IMPORT = "import { useSelectiveContextListenerNumber } from '../../components/selective-context/selective-context-manager-number';";

     public static final String SELECTIVE_DISPATCH_INIT = """
               const { currentState, dispatchUpdate } = useSelectiveContextDispatchNumber(
                 uniqueKey,
                 initialValue,
                 listenerKey
               );
             """;
}
