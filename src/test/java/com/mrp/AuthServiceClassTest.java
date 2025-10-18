
package com.mrp;

import com.mrp.service.AuthService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AuthServiceClassTest {
    @Test
    public void load() {
        assertNotNull(AuthService.class);
    }
}
