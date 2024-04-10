package com.futuredyme.ServiceLayers.V2.FrontEndGeneration;

public class ActionTemplate {

    /**
     * <ol>
     *     <li>Dto class name</li>
     *     <li>Id class type</li>
     *     <li>Path string</li>
     * </ol>
     * */
    public static final String COLLECTIONS = """
            'use server';
            import { generateBaseEndpointSet } from '../actions/template-endpoints';
            import { %1$s } from '../dtos/%1$sSchema';
                        
            export const {
              getPage,
              deleteIdList,
              postList,
              putList,
              getOne,
              postOne,
              putOne,
              deleteOne,
              getDtoListByBodyList,
              getDtoListByParamList
            } = generateBaseEndpointSet<
              %1$s,
              %2$s
            >(
              '%3$s'
            );
                        
                        
            """;
}
