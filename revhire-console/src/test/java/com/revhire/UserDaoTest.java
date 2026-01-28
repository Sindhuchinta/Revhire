package com.revhire;

import com.revhire.dao.UserDao;
import com.revhire.model.Role;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserDaoTest {

    @Test
    void insert_usesPreparedStatementAndReturnsGeneratedId() throws Exception {
        Connection c = mock(Connection.class);
        PreparedStatement ps = mock(PreparedStatement.class);
        ResultSet keys = mock(ResultSet.class);

        when(c.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS))).thenReturn(ps);
        when(ps.getGeneratedKeys()).thenReturn(keys);
        when(keys.next()).thenReturn(true);
        when(keys.getLong(1)).thenReturn(101L);

        UserDao dao = new UserDao();
        long id = dao.insert(c, Role.JOB_SEEKER, "A", "a@mail.com", "999", "hash");

        assertEquals(101L, id);

        ArgumentCaptor<String> sqlCap = ArgumentCaptor.forClass(String.class);
        verify(c).prepareStatement(sqlCap.capture(), eq(Statement.RETURN_GENERATED_KEYS));
        assertTrue(sqlCap.getValue().toLowerCase().contains("insert into users"));

        verify(ps).setString(1, "JOB_SEEKER");
        verify(ps).setString(2, "A");
        verify(ps).setString(3, "a@mail.com");
        verify(ps).setString(4, "999");
        verify(ps).setString(5, "hash");
        verify(ps).executeUpdate();
    }

    @Test
    void findByLogin_returnsNullWhenNoRow() throws Exception {
        Connection c = mock(Connection.class);
        PreparedStatement ps = mock(PreparedStatement.class);
        ResultSet rs = mock(ResultSet.class);

        when(c.prepareStatement(anyString())).thenReturn(ps);
        when(ps.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(false);

        UserDao dao = new UserDao();
        assertNull(dao.findByLogin(c, "x@mail.com"));

        verify(ps).setString(1, "x@mail.com");
        verify(ps).setString(2, "x@mail.com");
    }
}
