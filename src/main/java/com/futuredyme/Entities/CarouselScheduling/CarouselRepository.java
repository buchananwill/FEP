package com.futuredyme.Entities.CarouselScheduling;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface CarouselRepository extends JpaRepository<Carousel, UUID>, JpaSpecificationExecutor<Carousel> {
}