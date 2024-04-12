package com.futuredyme.ServiceLayers.V2.FrontEndGeneration;

public class ActionTemplates {

    public static final String HEADER = """
            'use server';
            import { %1$s } from '../dtos/%1$sSchema';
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
    public static final String BASE = """
                       
            export const {
              getPage,
              getAll,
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
    public static final String GRAPHS = """
                       
            export const { getGraph, getGraphByNodeList, getGraphByRootId, putGraph } =
             generateGraphEndpointSet<
              %1$s
            >(
              '%2$s'
            );
                        
                        
            """;
public static final String WITH_TYPE = """
        export const { getByTypeIdList } = generateWithTypeEndpointSet<%1$s>(
          '%2$s'
        );
                
        """;

public static final String INTERSECTION = """
        const {
          getByRowIdListAndColumnIdList,
          getColumnIdList,
          getByRowIdList,
          getIntersectionTable
        } = generateIntersectionEndpointSet<
          %1$s,
          %4$s,
          %5$s
        >(
          '%2$s'
        );
                
        """;
public static final String TRI_INTERSECTION = """

        export const {
          getByRowIdListAndColumnIdListAndLayerId,
          getByRowIdListAndLayerId,
          getColumnIdListAndLayerId,
          getTriIntersectionTable
        } = generateTriIntersectionEndpointSet<
          %1$s,
          %4$s,
          %5$s,
          %6$s
        >('%2$s');

        """;

}

