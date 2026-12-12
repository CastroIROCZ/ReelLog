package edu.cpp.reellog.fishing;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class RegistrationAcceptanceTest {
    @Autowired MockMvc mvc;
    @Autowired AccountRepository accounts;
    @Autowired PasswordEncoder encoder;
    private static final String PASSWORD = "TestCatch123!";

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder registration(
            String name, String password, String confirmation) {
        return post("/register")
                .param("username", name)
                .param("password", password)
                .param("confirmation", confirmation)
                .with(csrf());
    }

    @Test
    void registrationPageIsPublic() throws Exception {
        mvc.perform(get("/register")).andExpect(status().isOk()).andExpect(view().name("register"));
    }

    @Test
    void newAccountIsHashedAndCanLogin() throws Exception {
        mvc.perform(registration("FreshAngler", PASSWORD, PASSWORD))
                .andExpect(redirectedUrl("/login?registered"));
        var account = accounts.findByUsername("freshangler").orElseThrow();
        assertNotEquals(PASSWORD, account.passwordHash);
        assertTrue(encoder.matches(PASSWORD, account.passwordHash));
        mvc.perform(
                        post("/login")
                                .param("username", "FreshAngler")
                                .param("password", PASSWORD)
                                .with(csrf()))
                .andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withUsername("freshangler"));
    }

    @Test
    void existingUsernameCannotBeOverwritten() throws Exception {
        mvc.perform(registration("OtherAngler", PASSWORD, PASSWORD))
                .andExpect(redirectedUrl("/login?registered"));
        mvc.perform(registration("OTHERANGLER", "Different123!", "Different123!"))
                .andExpect(view().name("register"))
                .andExpect(model().attributeExists("registrationError"));
        assertTrue(
                encoder.matches(
                        PASSWORD,
                        accounts.findByUsername("otherangler").orElseThrow().passwordHash));
    }

    @Test
    void invalidAndMismatchedPasswordsAreRejected() throws Exception {
        mvc.perform(registration("invalid_name", "short", "short"))
                .andExpect(model().attributeExists("registrationError"));
        mvc.perform(registration("invalid_name", PASSWORD, "Different123!"))
                .andExpect(model().attributeExists("registrationError"));
        assertFalse(accounts.existsByUsername("invalid_name"));
    }

    @Test
    void registrationRequiresCsrf() throws Exception {
        mvc.perform(
                        post("/register")
                                .param("username", "csrf_test")
                                .param("password", PASSWORD)
                                .param("confirmation", PASSWORD))
                .andExpect(status().isForbidden());
        assertFalse(accounts.existsByUsername("csrf_test"));
    }
}
