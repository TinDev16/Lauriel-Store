package com.lauriel.store.config;

import com.lauriel.store.entity.Role;
import com.lauriel.store.repository.RoleRepository;
import com.lauriel.store.security.StoreRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(10)
@ConditionalOnProperty(
    name = "app.roles.initialize",
    havingValue = "true",
    matchIfMissing = true
)
public class RoleInitializer implements ApplicationRunner {

    private final RoleRepository roleRepository;

    @Autowired(required = false)
    private JdbcTemplate jdbc;

    public RoleInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (StoreRole roleName : StoreRole.values()) {
            if (roleRepository.findByRoleName(roleName.name()).isEmpty()) {
                Role role = new Role();
                role.setRoleName(roleName.name());
                roleRepository.save(role);
            }
        }
        migrateLegacyRoles();
    }

    private void migrateLegacyRoles() {
        if (jdbc == null) return;
        var manageOpt = roleRepository.findByRoleName(StoreRole.MANAGE.name());
        if (manageOpt.isEmpty()) return;
        Long manageId = manageOpt.get().getRoleId();
        for (String legacy : new String[] { "ADMIN", "STAFF" }) {
            roleRepository.findByRoleName(legacy).ifPresent(oldRole -> {
                jdbc.update("UPDATE users SET role_id = ? WHERE role_id = ?", manageId, oldRole.getRoleId());
                roleRepository.delete(oldRole);
            });
        }
    }
}
