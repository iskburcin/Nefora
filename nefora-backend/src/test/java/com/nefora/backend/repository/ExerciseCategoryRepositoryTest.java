package com.nefora.backend.repository;

import com.nefora.backend.entity.ExerciseCategory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ExerciseCategoryRepositoryTest {

    @Autowired
    private ExerciseCategoryRepository repository;

    @Test
    void findAllByIsActiveTrueOrderBySortOrderAsc_shouldReturnSortedCategories() {
        List<ExerciseCategory> result = repository.findAllByIsActiveTrueOrderBySortOrderAsc();

        assertFalse(result.isEmpty(), "Categories should be seeded and not empty");
        
        for (int i = 0; i < result.size() - 1; i++) {
            assertTrue(result.get(i).getSortOrder() <= result.get(i + 1).getSortOrder(),
                    "Categories should be ordered by sortOrder ascending");
        }
    }
}
