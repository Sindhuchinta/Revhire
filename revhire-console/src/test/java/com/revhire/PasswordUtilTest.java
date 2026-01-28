package com.revhire;

import com.revhire.util.PasswordUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class PasswordUtilTest {
    @Test
    void hashAndMatch() {
        String raw = "Hello@123";
        String h = PasswordUtil.hash(raw);
        Assertions.assertTrue(PasswordUtil.matches(raw, h));
        Assertions.assertFalse(PasswordUtil.matches("wrong", h));
    }
}
