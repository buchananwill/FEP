package com.futuredyme.Sandbox.SchoolGenerators.Json;

import org.springframework.transaction.annotation.Transactional;

public interface InitFromJson<T, U> {
    @Transactional
    void initEntitiesFromJson(String jsonClassPath);
}
