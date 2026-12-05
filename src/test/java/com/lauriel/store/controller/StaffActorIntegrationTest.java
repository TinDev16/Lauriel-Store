package com.lauriel.store.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lauriel.store.dto.request.CreateManagementAccountRequest;
import com.lauriel.store.dto.request.ResetPasswordRequest;
import com.lauriel.store.entity.User;
import com.lauriel.store.entity.enums.UserStatus;
import com.lauriel.store.repository.CustomerRepository;
import com.lauriel.store.repository.RoleRepository;
import com.lauriel.store.repository.UserRepository;
import com.lauriel.store.security.StoreRole;
import com.lauriel.store.security.StoreUserDetails;
import com.lauriel.store.service.AccountManagementService;
import com.lauriel.store.support.TestSchema;
import com.lauriel.store.support.TestSecrets;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class StaffActorIntegrationTest {

    private static final String PASSWORD = "StaffPassword@123";

    @Autowired
    WebApplicationContext context;

    @Autowired
    UserRepository users;

    @Autowired
    RoleRepository roles;

    @Autowired
    CustomerRepository customers;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    AccountManagementService accounts;

    @Autowired
    org.springframework.jdbc.core.JdbcTemplate jdbc;

    private final Map<StoreRole, User> fixtures = new HashMap<>();
    private MockMvc mvc;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry properties) {
        String databaseUrl =
            "jdbc:h2:mem:staff_actor_" + java.util.UUID.randomUUID() +
            ";MODE=MySQL;DB_CLOSE_DELAY=-1";
        properties.add("spring.datasource.url", () -> databaseUrl);
        properties.add("spring.datasource.username", () -> "sa");
        properties.add("spring.datasource.password", () -> "");
        properties.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        properties.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        properties.add("app.jwt.secret", TestSecrets::randomBase64);
    }

    @BeforeEach
    void setup() {
        jdbc.execute("ALTER TABLE users ALTER COLUMN created_at SET DEFAULT CURRENT_TIMESTAMP");
        mvc = MockMvcBuilders.webAppContextSetup(context)
            .apply(springSecurity())
            .build();
        customers.deleteAllInBatch();
        users.deleteAllInBatch();
        fixtures.clear();
        for (StoreRole role : StoreRole.values()) {
            User user = new User();
            user.setUsername("stafftest-" + role.name().toLowerCase());
            user.setFullName("Test " + role.name());
            user.setEmail("stafftest-" + role.name().toLowerCase() + "@example.com");
            user.setPasswordHash(encoder.encode(PASSWORD));
            user.setRole(roles.findByRoleName(role.name()).orElseThrow());
            user.setStatus(UserStatus.ACTIVE);
            user.setCreatedAt(java.time.LocalDateTime.now());
            fixtures.put(role, users.saveAndFlush(user));
        }
    }

    @Test
    void loginRedirectsEachRoleToCorrectDestination() throws Exception {
        mvc.perform(formLogin("/login")
                .user(fixtures.get(StoreRole.STAFF).getUsername())
                .password(PASSWORD))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/staff/orders"));

        mvc.perform(formLogin("/login")
                .user(fixtures.get(StoreRole.MANAGE).getUsername())
                .password(PASSWORD))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/manage"));

        mvc.perform(formLogin("/login")
                .user(fixtures.get(StoreRole.SUPER_ADMIN).getUsername())
                .password(PASSWORD))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/manage/accounts"));
    }

    @Test
    void inactiveStaffCannotLogin() throws Exception {
        User staffUser = fixtures.get(StoreRole.STAFF);
        staffUser.setStatus(UserStatus.INACTIVE);
        users.saveAndFlush(staffUser);

        mvc.perform(formLogin("/login")
                .user(staffUser.getUsername())
                .password(PASSWORD))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void staffCanAccessAllStaffPagesAndIsDeniedManagePages() throws Exception {
        StoreUserDetails staffPrincipal = new StoreUserDetails(fixtures.get(StoreRole.STAFF));

        String[] allowedStaffUrls = {
            "/staff/orders",
            "/staff/products",
            "/staff/inventory",
            "/staff/inventory?view=variant&threshold=5",
            "/staff/inventory/transactions",
            "/staff/purchase-receipts",
            "/staff/purchase-receipts/new",
            "/staff/customers",
            "/staff/suppliers",
            "/staff/profile",
            "/staff/profile/change-password",
        };
        for (String url : allowedStaffUrls) {
            mvc.perform(get(url).with(user(staffPrincipal)))
                .andExpect(status().isOk());
        }

        String[] forbiddenManageUrls = {
            "/manage",
            "/manage/accounts",
            "/manage/statistics",
            "/manage/products/new",
            "/manage/categories",
            "/manage/sizes",
            "/manage/colors",
            "/manage/promotions",
            "/manage/vouchers",
        };
        for (String url : forbiddenManageUrls) {
            mvc.perform(get(url).with(user(staffPrincipal)))
                .andExpect(status().isForbidden());
        }

        StoreUserDetails managePrincipal = new StoreUserDetails(fixtures.get(StoreRole.MANAGE));
        String[] manageSharedUrls = {
            "/manage/orders",
            "/manage/products",
            "/manage/inventory",
            "/manage/inventory/transactions",
            "/manage/purchase-receipts",
            "/manage/purchase-receipts/new",
            "/manage/customers",
            "/manage/suppliers",
            "/manage/promotions/overview?tab=promotions",
            "/manage/promotions/overview?tab=vouchers",
            "/manage/promotions/overview?tab=order-promotions",
        };
        for (String url : manageSharedUrls) {
            mvc.perform(get(url).with(user(managePrincipal)))
                .andExpect(status().isOk());
        }
    }

    @Test
    void customerIsDeniedAllStaffPages() throws Exception {
        StoreUserDetails customerPrincipal = new StoreUserDetails(fixtures.get(StoreRole.CUSTOMER));
        mvc.perform(get("/staff/orders").with(user(customerPrincipal)))
            .andExpect(status().isForbidden());
        mvc.perform(get("/staff/purchase-receipts").with(user(customerPrincipal)))
            .andExpect(status().isForbidden());
    }

    @Test
    void superAdminCanCreateAndResetStaffAccount() {
        User superAdmin = fixtures.get(StoreRole.SUPER_ADMIN);
        var created = accounts.create(
            superAdmin.getUserId(),
            new CreateManagementAccountRequest(
                "newstaff01",
                "Secret@123",
                "Secret@123",
                "Nhan Vien Moi",
                "newstaff01@example.com",
                "0901234567",
                StoreRole.STAFF,
                UserStatus.ACTIVE
            )
        );
        assertThat(created.role()).isEqualTo(StoreRole.STAFF);

        accounts.resetPassword(
            superAdmin.getUserId(),
            created.userId(),
            new ResetPasswordRequest("NewSecret@123", "NewSecret@123")
        );
        User reloaded = users.findById(created.userId()).orElseThrow();
        assertThat(encoder.matches("NewSecret@123", reloaded.getPasswordHash())).isTrue();
    }

    @Test
    void staffCanUpdateOwnProfileAndChangePassword() throws Exception {
        User staffUser = fixtures.get(StoreRole.STAFF);
        StoreUserDetails staffPrincipal = new StoreUserDetails(staffUser);

        mvc.perform(post("/staff/profile")
                .with(user(staffPrincipal))
                .with(csrf())
                .param("fullName", "Nhan Vien Cap Nhat")
                .param("email", "updated-staff@example.com")
                .param("phone", "0912345678"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/staff/profile"));

        User updated = users.findById(staffUser.getUserId()).orElseThrow();
        assertThat(updated.getFullName()).isEqualTo("Nhan Vien Cap Nhat");
        assertThat(updated.getRole().getRoleName()).isEqualTo("STAFF");
        assertThat(updated.getStatus()).isEqualTo(UserStatus.ACTIVE);

        mvc.perform(post("/staff/profile/change-password")
                .with(user(staffPrincipal))
                .with(csrf())
                .param("currentPassword", PASSWORD)
                .param("newPassword", "StaffNewPass@123")
                .param("confirmPassword", "StaffNewPass@123"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/staff/profile"));

        User afterPw = users.findById(staffUser.getUserId()).orElseThrow();
        assertThat(encoder.matches("StaffNewPass@123", afterPw.getPasswordHash())).isTrue();
    }
}
