
package com.mrp;

import com.mrp.service.MediaService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;

public class MediaServiceTest {
    @Test
    public void testSearchParsing() throws Exception {
        Map<String,String> q = Map.of("title","Star","type","MOVIE","year","2020","ageMin","12","sort","score");
        assertNotNull(MediaService.search(q));
    }
}
