package com.ecommerce.ecommerce.config;

import com.ecommerce.ecommerce.model.Role;
import com.ecommerce.ecommerce.repo.RoleRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class RoleInitializer implements CommandLineRunner {

    private final RoleRepo roleRepo;

    public RoleInitializer(RoleRepo roleRepo) {
        this.roleRepo = roleRepo;
    }

    @Override
    public void run(String... args) throws Exception {
        // لو ADMIN مش موجود، نحفظه
        if (roleRepo.findByName("ADMIN").isEmpty()) {
            roleRepo.save(Role.builder().name("ADMIN").build());
            System.out.println("Role ADMIN created");
        }

        // لو CUSTOMER مش موجود، نحفظه
        if (roleRepo.findByName("CUSTOMER").isEmpty()) {
            roleRepo.save(Role.builder().name("CUSTOMER").build());
            System.out.println("Role CUSTOMER created");
        }
    }
}