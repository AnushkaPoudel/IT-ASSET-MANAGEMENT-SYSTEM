package org.app.itassetmanagementsystem.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.app.itassetmanagementsystem.helper.IntegrationTestHelper;
import org.app.itassetmanagementsystem.repository.AssetAssignmentRepository;
import org.app.itassetmanagementsystem.repository.AssetRepository;
import org.app.itassetmanagementsystem.repository.RequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public abstract class BaseIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected TestDataFactory testDataFactory;

    @Autowired
    protected TestTokenProvider testTokenProvider;

    @Autowired
    protected RequestRepository requestRepository;

    @Autowired
    protected AssetRepository assetRepository;

    @Autowired
    protected AssetAssignmentRepository assignmentRepository;

    @Autowired
    protected IntegrationTestHelper integrationHelper;

    @BeforeEach
    void setUp() {

        // Reserved for future common setup
    }

    protected String toJson(Object object) throws Exception {

        return objectMapper.writeValueAsString(object);
    }

    protected MediaType json() {

        return MediaType.APPLICATION_JSON;
    }
}