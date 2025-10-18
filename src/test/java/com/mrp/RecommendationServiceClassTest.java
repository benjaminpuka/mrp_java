
package com.mrp;

import com.mrp.service.RecommendationService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RecommendationServiceClassTest {
    @Test
    public void load() {
        assertNotNull(RecommendationService.class);
    }
}
