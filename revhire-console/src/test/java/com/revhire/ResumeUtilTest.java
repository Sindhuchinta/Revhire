package com.revhire;

import com.revhire.util.ResumeUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class ResumeUtilTest {
    @Test
    void buildResumeContainsSections() {
        String r = ResumeUtil.build("obj", "edu", "exp", "skills", "proj");
        Assertions.assertTrue(r.contains("OBJECTIVE:"));
        Assertions.assertTrue(r.contains("EDUCATION:"));
        Assertions.assertTrue(r.contains("EXPERIENCE:"));
        Assertions.assertTrue(r.contains("SKILLS:"));
        Assertions.assertTrue(r.contains("PROJECTS:"));
    }
}
