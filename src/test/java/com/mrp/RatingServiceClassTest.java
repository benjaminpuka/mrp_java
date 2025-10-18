
package com.mrp;

import com.mrp.service.RatingService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RatingServiceClassTest {
    @Test
    public void load() {
        assertNotNull(RatingService.class);
    }
}
