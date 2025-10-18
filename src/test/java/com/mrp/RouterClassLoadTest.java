
package com.mrp;

import com.mrp.http.Router;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RouterClassLoadTest {
    @Test
    public void classLoads() throws Exception {
        assertNotNull(Router.class);
    }
}
