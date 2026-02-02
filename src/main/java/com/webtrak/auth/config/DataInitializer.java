package com.webtrak.auth.config;

import com.webtrak.auth.entity.Role;
import com.webtrak.auth.entity.RoleType;
import com.webtrak.auth.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) {
        for (RoleType type : Arrays.asList(RoleType.ADMIN, RoleType.HR, RoleType.MANAGER, RoleType.EMPLOYEE)) {
            roleRepository.findByName(type).orElseGet(() ->
                    roleRepository.save(Role.builder().name(type).description(type.name() + " role").build())
            );
        }
    }
}
