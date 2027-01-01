package com.careers.valo;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.careers.valo.models.UserModel;
import com.careers.valo.repositories.UserRespository;

import jakarta.servlet.Filter;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=none")
class LoginSecurityTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    @Qualifier("springSecurityFilterChain")
    private Filter securityFilter;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private UserRespository userRepository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(securityFilter).build();
    }

    @Test
    void authenticatesUsingEmailAndRenderedCsrfToken() throws Exception {
        UserModel user = new UserModel();
        user.setEmail("user@example.com");
        user.setPassword(passwordEncoder.encode("password"));
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        MvcResult loginPage = mvc.perform(get("/login")).andExpect(status().isOk()).andReturn();
        Matcher token = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"")
                .matcher(loginPage.getResponse().getContentAsString());
        assertTrue(token.find(), "The login form should include a CSRF token");

        MvcResult login = mvc.perform(post("/login")
                        .session((MockHttpSession) loginPage.getRequest().getSession(false))
                        .param("_csrf", token.group(1))
                        .param("email", user.getEmail())
                        .param("password", "password"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        mvc.perform(get("/Jobs").session((MockHttpSession) login.getRequest().getSession(false)))
                .andExpect(status().isOk());
    }

    @Test
    void rejectsLoginWithoutCsrfToken() throws Exception {
        mvc.perform(post("/login").param("email", "user@example.com").param("password", "password"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsUnknownEmail() throws Exception {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        MvcResult loginPage = mvc.perform(get("/login")).andExpect(status().isOk()).andReturn();
        Matcher token = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"")
                .matcher(loginPage.getResponse().getContentAsString());
        assertTrue(token.find(), "The login form should include a CSRF token");

        mvc.perform(post("/login")
                        .session((MockHttpSession) loginPage.getRequest().getSession(false))
                        .param("_csrf", token.group(1))
                        .param("email", "missing@example.com")
                        .param("password", "password"))
                .andExpect(redirectedUrl("/login?error=true"));
    }
}
