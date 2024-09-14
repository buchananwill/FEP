package com.futuredyme.Sandbox.GeneratorsV2;

import com.futuredyme.Dto.Generic.Tertiary.UserRoleDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrder;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrderItem;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Component
public class JuddStudentsGeneratorV2 {

    public static final int YEAR_ELEVEN_DO_NOT_CHOOSE_RS = 11;
    private final UserRoleGenerator userRoleGenerator;

    public JuddStudentsGeneratorV2(UserRoleGenerator userRoleGenerator) {
        this.userRoleGenerator = userRoleGenerator;
    }

    @Transactional
    public List<UserRoleDto> generateYearGroup(Integer levelOrdinal, Long knowledgeLevelSeriesId, Map<String, Integer> itemFrequencyMap, int howMany) {
        List<Predicate<CarouselOrder>> predicateList = new ArrayList<>();
        predicateList.add(getALevelMathsPredicate());
        predicateList.add(getGCSEPredicate());
        return userRoleGenerator.generateUserRolesWithCarouselOrders(
                PartyAndRoleTypes.STUDENT_USER_ROLE_TYPE_NAME,
                knowledgeLevelSeriesId,
                howMany,
                itemFrequencyMap,
                predicateList,
                levelOrdinal
        );
    }

    // A-Level Maths Predicate
    private Predicate<CarouselOrder> getALevelMathsPredicate() {
        return (carouselOrder -> {
            CarouselGroup carouselGroup = carouselOrder.getCarouselGroup();
            if (carouselGroup.getKnowledgeLevel().getLevelOrdinal() < 12) return true; // Pass through non-A-level orders
            Set<String> workTaskTypeNameSet = getLessonNameSet(carouselOrder);
            /*
            * Fail conditions:
            * 1. OrderItem count == carousel count and ONLY ONE OF FM1 or FM2
            * 2. Maths && EITHER OF FM1 or FM2
            * */
            boolean hasMaths = workTaskTypeNameSet.contains(AcademicConstants.MATHS);
                boolean hasFM1 = workTaskTypeNameSet.contains(AcademicConstants.FURTHER_MATHS_1);
                boolean hasFM2 = workTaskTypeNameSet.contains(AcademicConstants.FURTHER_MATHS_2);
            if (hasMaths) return !(hasFM2 || hasFM1);
            if (workTaskTypeNameSet.size() == carouselGroup.getCarousels().size()) {
                return hasFM1 == hasFM2;
            }
            return true;
        });
    }



    private Predicate<CarouselOrder> getGCSEPredicate() {
        Set<String> languages = Set.of(AcademicConstants.FRENCH, AcademicConstants.GERMAN);
        return (carouselOrder -> {
            CarouselGroup carouselGroup = carouselOrder.getCarouselGroup();
            Integer levelOrdinal = carouselGroup.getKnowledgeLevel().getLevelOrdinal();
            if (levelOrdinal > 11) return true; // Pass through non-A-level orders
            Set<String> workTaskTypeNameSet = getLessonNameSet(carouselOrder);
            if (levelOrdinal == 11 && workTaskTypeNameSet.contains(AcademicConstants.RS)) return false;
            int requiredItems = carouselGroup.getCarousels().size();
            int currentItems = workTaskTypeNameSet.size();
            if (requiredItems > (currentItems + 1)) return true; // Assume no restriction until down to the last two choices;
            boolean languageChosen = languages.stream().anyMatch(workTaskTypeNameSet::contains);
            boolean rsChosen = levelOrdinal == YEAR_ELEVEN_DO_NOT_CHOOSE_RS || workTaskTypeNameSet.contains(AcademicConstants.RS);
            if (requiredItems == (currentItems + 1)) {
            return languageChosen || rsChosen;
            }; // Assume no restriction until down to the last two choices;
            if (requiredItems == currentItems) {
                return languageChosen && rsChosen;
            }
            else return true;
        });
    }

    @NotNull
    private static Set<String> getLessonNameSet(CarouselOrder carouselOrder) {
        return carouselOrder.getOrderItems().stream()
                .map(CarouselOrderItem::getWorkProjectSeriesSchema)
                .map(CarouselOrderGenerator::trimToSimpleName)
                .collect(Collectors.toSet());
    }


}
