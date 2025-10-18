
package com.mrp;

import com.mrp.service.MediaService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MediaServiceClassTest {
    @Test
    public void load() {
        assertNotNull(MediaService.class);
    }
}
