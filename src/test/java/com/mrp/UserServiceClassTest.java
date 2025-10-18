
package com.mrp;

import com.mrp.service.UserService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UserServiceClassTest {
    @Test
    public void load() {
        assertNotNull(UserService.class);
    }
}
