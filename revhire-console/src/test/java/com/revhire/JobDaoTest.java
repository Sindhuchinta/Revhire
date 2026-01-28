package com.revhire;

import com.revhire.dao.JobDao;
import org.junit.jupiter.api.Test;

import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class JobDaoTest {

    @Test
    void create_handlesNullOptionalFields() throws Exception {
        Connection c = mock(Connection.class);
        PreparedStatement ps = mock(PreparedStatement.class);
        ResultSet keys = mock(ResultSet.class);

        when(c.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS))).thenReturn(ps);
        when(ps.getGeneratedKeys()).thenReturn(keys);
        when(keys.next()).thenReturn(true);
        when(keys.getLong(1)).thenReturn(55L);

        JobDao dao = new JobDao();
        long jobId = dao.create(c, 9L, "Dev", "desc", "java", 2, "BTech", "Hyd", null, null, "FULL_TIME", null);

        assertEquals(55L, jobId);
        verify(ps).setNull(8, Types.INTEGER);
        verify(ps).setNull(9, Types.INTEGER);
        verify(ps).setNull(11, Types.DATE);
        verify(ps).executeUpdate();
    }
}
