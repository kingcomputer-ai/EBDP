package com.ebdp.repair;

import com.ebdp.repair.dto.RegisterRequestDto;
import com.ebdp.repair.dto.RepairRequestCreateDto;
import com.ebdp.repair.entity.RepairCategory;
import com.ebdp.repair.entity.RepairRequest;
import com.ebdp.repair.entity.User;
import com.ebdp.repair.entity.enums.ServiceMode;
import com.ebdp.repair.repository.RepairCategoryRepository;
import com.ebdp.repair.repository.RepairRequestRepository;
import com.ebdp.repair.repository.UserRepository;
import com.ebdp.repair.service.RepairRequestService;
import com.ebdp.repair.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies TEST 18 (data persistence across application restart) and
 * production-mode startup (app.demo-data.enabled=false still seeds all 9 repair categories).
 */
class EbdpPersistenceAndProductionStartupTest {

    @TempDir
    Path tempDir;

    @Test
    void test18_productionStartupSeedsCategoriesAndDataPersistsAcrossRestart() {
        String dbUrl = "jdbc:h2:file:" + tempDir.resolve("ebdp_restart_db").toAbsolutePath() + ";MODE=MySQL";
        String mediaDir = tempDir.resolve("media").toAbsolutePath().toString();

        Long savedRequestId;

        String[] bootArgs = new String[]{
                "--spring.datasource.url=" + dbUrl,
                "--spring.datasource.username=sa",
                "--spring.datasource.password=",
                "--spring.datasource.driver-class-name=org.h2.Driver",
                "--spring.jpa.hibernate.ddl-auto=update",
                "--spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
                "--spring.flyway.enabled=false",
                "--app.demo-data.enabled=false",
                "--app.media.storage-dir=" + mediaDir,
                "--spring.security.oauth2.client.registration.google.client-id=test",
                "--spring.security.oauth2.client.registration.google.client-secret=test",
                "--server.port=0"
        };

        // First boot with app.demo-data.enabled=false (production behavior)
        try (ConfigurableApplicationContext ctx1 = new SpringApplicationBuilder(EbdpRepairApplication.class)
                .run(bootArgs)) {

            RepairCategoryRepository categoryRepo = ctx1.getBean(RepairCategoryRepository.class);
            UserRepository userRepo = ctx1.getBean(UserRepository.class);
            UserService userService = ctx1.getBean(UserService.class);
            RepairRequestService requestService = ctx1.getBean(RepairRequestService.class);

            // Production mode seeds all 9 core categories without demo accounts
            assertEquals(9, categoryRepo.count());
            assertEquals(0, userRepo.count());

            RegisterRequestDto reg = new RegisterRequestDto();
            reg.setAccountType("CUSTOMER");
            reg.setFullName("Restart Test Customer");
            reg.setEmail("restart@ebdp.et");
            reg.setPhone("+251911223399");
            reg.setPassword("secret123");
            reg.setAddress("Kebele 01");
            User savedUser = userService.registerPublicUser(reg);

            RepairCategory cat = categoryRepo.findAll().get(0);
            RepairRequestCreateDto reqDto = new RepairRequestCreateDto();
            reqDto.setCategoryId(cat.getId());
            reqDto.setServiceMode(ServiceMode.HOME_SERVICE);
            reqDto.setServiceLocation("Kebele 01, Debre Berhan");
            reqDto.setDescription("Persistent booking test across restart.");
            reqDto.setPreferredDatetime(LocalDateTime.now().plusDays(1));
            RepairRequest savedReq = requestService.createRequest(savedUser.getId(), reqDto);
            savedRequestId = savedReq.getId();
        }

        // Second boot on the same database file -> data must still be present
        try (ConfigurableApplicationContext ctx2 = new SpringApplicationBuilder(EbdpRepairApplication.class)
                .run(bootArgs)) {

            RepairCategoryRepository categoryRepo = ctx2.getBean(RepairCategoryRepository.class);
            UserRepository userRepo = ctx2.getBean(UserRepository.class);
            RepairRequestRepository requestRepo = ctx2.getBean(RepairRequestRepository.class);

            assertEquals(9, categoryRepo.count());
            assertTrue(userRepo.findByEmailIgnoreCase("restart@ebdp.et").isPresent());
            assertTrue(requestRepo.findById(savedRequestId).isPresent());
            assertEquals("Persistent booking test across restart.",
                    requestRepo.findById(savedRequestId).orElseThrow().getDescription());
        }
    }
}
