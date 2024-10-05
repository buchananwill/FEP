package com.futuredyme.ServiceLayers.Hibernate.UpdateBean;

import org.hibernate.boot.model.naming.*;
import org.hibernate.boot.model.source.spi.AttributePath;
import org.hibernate.boot.spi.MetadataBuildingContext;

public class CamelCaseToUnderscoresImplicitNamingStrategy extends ImplicitNamingStrategyJpaCompliantImpl {

    @Override
    protected Identifier toIdentifier(String stringForm, MetadataBuildingContext buildingContext) {
        return super.toIdentifier(addUnderscores(stringForm), buildingContext);
    }

    @Override
    public Identifier determinePrimaryTableName(ImplicitEntityNameSource source) {
        return toIdentifier(transformEntityName(source.getEntityNaming()), source.getBuildingContext());
    }

    @Override
    public Identifier determineBasicColumnName(ImplicitBasicColumnNameSource source) {
        return toIdentifier(transformAttributePath(source.getAttributePath()), source.getBuildingContext());
    }

    protected String transformEntityName(EntityNaming entityNaming) {
        return addUnderscores(entityNaming.getJpaEntityName());
    }

    protected String transformAttributePath(AttributePath attributePath) {
        return addUnderscores(attributePath.getProperty());
    }

    protected String addUnderscores(String name) {
        StringBuilder result = new StringBuilder(name.replace('.', '_'));
        for (int i = 1; i < result.length() - 1; i++) {
            if (Character.isLowerCase(result.charAt(i - 1)) &&
                    Character.isUpperCase(result.charAt(i)) &&
                    Character.isLowerCase(result.charAt(i + 1))) {
                result.insert(i++, '_');
            }
        }
        return result.toString().toLowerCase();
    }
}
