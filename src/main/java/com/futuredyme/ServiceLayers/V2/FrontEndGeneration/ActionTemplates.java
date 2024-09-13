package com.futuredyme.ServiceLayers.V2.FrontEndGeneration;

public class ActionTemplates {

    public static final String HEADER = """
            'use server';
            import { %1$s } from '@/api/generated-types/generated-types';
            """;

    public static final String BASE_IMPORT = """
            import { generateBaseEndpointSet } from '../actions/template-base-endpoints';
            """;

    public static final String GRAPHS_IMPORT = """
            import { generateGraphEndpointSet } from '../actions/template-graph-endpoints';
            """;

    public static final String WITH_TYPE_IMPORT = """
            import { generateWithTypeEndpointSet } from '../actions/template-type-endpoints';
            """;

    public static final String INTERSECTION_IMPORT = """
            import { generateIntersectionEndpointSet } from '../actions/template-intersection-endpoints';
            """;

    public static final String TRI_INTERSECTION_IMPORT = """
            import { generateTriIntersectionEndpointSet } from '../actions/template-tri-intersection-endpoints';
            """;

    /**
     * <ol>
     *     <li>Dto class name</li>
     *     <li>Id class type</li>
     *     <li>Path string</li>
     * </ol>
     * */

    public static final String B_EXPORTS = """
            getPage,
            getAll,
            getIdList,
            deleteIdList,
            postList,
            putList,
            getOne,
            postOne,
            putOne,
            deleteOne,
            getDtoListByBodyList,
            getDtoListByParamList,
            getDtoListByExampleList
            """;
    public static final String BASE = """
            
            const {
            """ +
            B_EXPORTS +
            """
            } = generateBaseEndpointSet<
              %1$s,
              %2$s
            >(
              '%3$s'
            );
                        
                        
            """;

    /**
     * <ol>
     *     <li>Dto class name</li>
     *     <li>Path string</li>
     * </ol>
     */

    public static final String G_EXPORTS = "getGraph, getGraphByNodeList, getGraphByRootId, putGraph, getRootNodeList";
    public static final String GRAPHS = """
           
            const {
            """
            +G_EXPORTS+ """
             } =
             generateGraphEndpointSet<
              %1$s
            >(
              '%2$s'
            );
                        
                        
            """;

    public static final String W_T_EXPORTS = "getByTypeIdList";
public static final String WITH_TYPE = """
        const {
        """
        +W_T_EXPORTS+
        """
          } = generateWithTypeEndpointSet<%1$s>(
          '%2$s'
        );
                
        """;

public static final String I_EXPORTS = """
                  getByRowIdListAndColumnIdList,
                  getDtoTableByRowIdList,
                  getColumnIdList,
                  getByRowIdList,
                  getIntersectionTable
        """;

public static final String INTERSECTION = """
        const {
        """
        +I_EXPORTS+
        """
        } = generateIntersectionEndpointSet<
          %1$s,
          %4$s,
          %5$s
        >(
          '%2$s'
        );
                
        """;

    public static final String T_I_EXPORTS = """
          getByRowIdListAndColumnIdListAndLayerId,
          getByRowIdListAndLayerId,
          getColumnIdListAndLayerId,
          getTriIntersectionTable

        """;
public static final String TRI_INTERSECTION = """

        const {
        """
        + T_I_EXPORTS +
        """
        } = generateTriIntersectionEndpointSet<
          %1$s,
          %4$s,
          %5$s,
          %6$s
        >('%2$s');

        """;


public static final String EXPORTS_FOOTER = """
        export {
            %1$s
        }
                
        """;

public static final String ENTITY_CLASS_MAP = """
        export const EntityClassMap = {
          %s
        } as const;
        
        export type EntityClass = (typeof EntityClassMap)[keyof typeof EntityClassMap];
        """;

public static final String PROPERTY_DECLARATION = " %1$s: '%2$s'";

public static final String WILDCARD_IMPORT_TEMPLATE = """
        import * as %s from './generated-actions/%s';
        """;

public static final String API_BARREL_EXPORT = """
        export const Api = {
        %s
        } as const;
        """;
}




