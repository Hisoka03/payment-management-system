package com.example.payment.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Checks the role based access (uses the fake data loaded at startup).
 */
@SpringBootTest
@AutoConfigureMockMvc
class SecurityAccessTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void anonymousUserIsSentToLoginPage() throws Exception {
        mockMvc.perform(get("/transactions").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void loginPageIsPublic() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isOk());
    }

    @Test
    void adminCanLogin() throws Exception {
        mockMvc.perform(formLogin().user("admin").password("admin123"))
                .andExpect(authenticated().withRoles("ADMIN"));
    }

    @Test
    void wrongPasswordIsRefused() throws Exception {
        mockMvc.perform(formLogin().user("admin").password("wrong"))
                .andExpect(unauthenticated());
    }

    @Test
    void deactivatedAccountCannotLogin() throws Exception {
        mockMvc.perform(formLogin().user("karim").password("user123"))
                .andExpect(unauthenticated());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanOpenAdminPages() throws Exception {
        mockMvc.perform(get("/users")).andExpect(status().isOk());
        mockMvc.perform(get("/users/new")).andExpect(status().isOk());
        mockMvc.perform(get("/users/2/edit")).andExpect(status().isOk());
        mockMvc.perform(get("/settings")).andExpect(status().isOk());
        mockMvc.perform(get("/dashboard")).andExpect(status().isOk());
        mockMvc.perform(get("/monitoring")).andExpect(status().isOk());
        mockMvc.perform(get("/transactions/1")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCannotRegisterTransactions() throws Exception {
        mockMvc.perform(get("/transactions/new")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "manager", roles = "PAYMENT_MANAGER")
    void managerCanOpenHisPages() throws Exception {
        mockMvc.perform(get("/transactions")).andExpect(status().isOk());
        mockMvc.perform(get("/transactions").param("status", "PENDING").param("page", "0"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/transactions/new")).andExpect(status().isOk());
        mockMvc.perform(get("/transactions/1")).andExpect(status().isOk());
        mockMvc.perform(get("/dashboard").param("status", "SUCCESSFUL")).andExpect(status().isOk());
        mockMvc.perform(get("/monitoring")).andExpect(status().isOk());
        mockMvc.perform(get("/reports/export")).andExpect(status().isOk());
        mockMvc.perform(get("/api/stats")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "manager", roles = "PAYMENT_MANAGER")
    void managerCannotOpenUserManagement() throws Exception {
        mockMvc.perform(get("/users")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "amira", roles = "USER")
    void standardUserSeesOnlyHisPages() throws Exception {
        mockMvc.perform(get("/transactions")).andExpect(status().isOk());
        mockMvc.perform(get("/transactions/new")).andExpect(status().isOk());
        mockMvc.perform(get("/api/transactions")).andExpect(status().isOk());
        mockMvc.perform(get("/users")).andExpect(status().isForbidden());
        mockMvc.perform(get("/dashboard")).andExpect(status().isForbidden());
        mockMvc.perform(get("/monitoring")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "amira", roles = "USER")
    void accessDeniedPageWorksForGetAndPost() throws Exception {
        mockMvc.perform(get("/access-denied")).andExpect(status().isOk());
        mockMvc.perform(post("/access-denied").with(csrf())).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "amira", roles = "USER")
    void standardUserCannotChangeStatus() throws Exception {
        mockMvc.perform(post("/transactions/1/status").param("newStatus", "SUCCESSFUL").with(csrf()))
                .andExpect(status().isForbidden());
    }
}
