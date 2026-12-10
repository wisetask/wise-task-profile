package ru.leti.wise.task.profile.it;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.leti.wise.task.profile.model.ForbiddenWord;
import ru.leti.wise.task.profile.model.Role;
import ru.leti.wise.task.profile.model.RoleMappingEntity;
import ru.leti.wise.task.profile.repository.ForbiddenWordRepository;
import ru.leti.wise.task.profile.repository.ProfileRepository;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "spring.grpc.server.port=0")
@Testcontainers
public class ForbiddenWordIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private ForbiddenWordRepository forbiddenWordRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Test
    public void testSystemProfileCreatedByLiquibase() {
        var profile = profileRepository.findById(UUID.fromString("00000000-0000-0000-0000-000000000000"))
                .orElseThrow();

        assertEquals("System", profile.getFirstName());
        assertEquals("Wise", profile.getLastName());
        assertEquals("Task", profile.getPatronymic());
        assertEquals(
            List.of(Role.AUTHOR),
            profile.getRoles().stream().map(RoleMappingEntity::getRole).toList()
        );
        assertEquals("system@wise-task.local", profile.getEmail());
    }

    @Test
    @Transactional
    public void testSimpleWordCheck() {
        forbiddenWordRepository.save(ForbiddenWord.builder()
                        .word("арбуз")
                .build());
        assertTrue(forbiddenWordRepository.doesMatchAnyWord("тестарбузтест"));
        assertTrue(forbiddenWordRepository.doesMatchAnyWord("АРбузтест"));
        assertTrue(forbiddenWordRepository.doesMatchAnyWord("ТЕСТАРбуЗ"));
    }


    @Test
    @Transactional
    public void testWordThatNotInDb() {
        forbiddenWordRepository.save(ForbiddenWord.builder()
                .word("арбуз")
                .build());
        assertFalse(forbiddenWordRepository.doesMatchAnyWord("хлебтестхлеб"));
    }

}
