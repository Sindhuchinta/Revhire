package com.revhire;

import com.revhire.dao.SecurityDao;
import com.revhire.dao.UserDao;
import com.revhire.model.Role;
import com.revhire.model.User;
import com.revhire.service.AuthService;
import com.revhire.util.ConnectionProvider;
import com.revhire.util.PasswordUtil;
import org.junit.jupiter.api.Test;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AuthServiceTest {

    @Test
    void login_invalidPassword_incrementsAttemptsAndLocksAt5() throws Exception {
        UserDao userDao = mock(UserDao.class);
        SecurityDao securityDao = mock(SecurityDao.class);
        Connection c = mock(Connection.class);
        ConnectionProvider cp = () -> c;

        User u = new User(10L, Role.JOB_SEEKER, "Navya", "n@mail.com", "999", false);
        when(userDao.findByLogin(c, "n@mail.com")).thenReturn(u);
        when(userDao.getPasswordHash(c, 10L)).thenReturn(PasswordUtil.hash("correct"));
        when(userDao.getFailedAttempts(c, 10L)).thenReturn(5);

        AuthService service = new AuthService(userDao, securityDao, cp);

        User res = service.login("n@mail.com", "wrong");
        assertNull(res);

        verify(userDao).incFailedAttempts(c, 10L);
        verify(userDao).getFailedAttempts(c, 10L);
        verify(userDao).lock(c, 10L);
        verify(c).commit();
        verify(c).close();
    }

    @Test
    void login_success_resetsFailedAttempts() throws Exception {
        UserDao userDao = mock(UserDao.class);
        SecurityDao securityDao = mock(SecurityDao.class);
        Connection c = mock(Connection.class);
        ConnectionProvider cp = () -> c;

        User u = new User(11L, Role.EMPLOYER, "Emp", "e@mail.com", "888", false);
        when(userDao.findByLogin(c, "e@mail.com")).thenReturn(u);
        when(userDao.getPasswordHash(c, 11L)).thenReturn(PasswordUtil.hash("pass"));

        AuthService service = new AuthService(userDao, securityDao, cp);

        User res = service.login("e@mail.com", "pass");
        assertNotNull(res);
        assertEquals(11L, res.getUserId());

        verify(userDao).resetFailedAttempts(c, 11L);
        verify(c).commit();
        verify(c).close();
    }
}
