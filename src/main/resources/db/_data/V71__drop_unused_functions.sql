DROP FUNCTION create_classification_set_view(classified_entity TEXT, other_entity TEXT);
DROP FUNCTION create_classification_view(related_entity TEXT, source_table TEXT, classified_entity TEXT);
DROP FUNCTION create_complementary_classification_view(classified_entity TEXT, other_entity TEXT, role_entity TEXT);
DROP FUNCTION create_suitability_view(suitability_table TEXT, resource_entity TEXT, role_entity_type TEXT);