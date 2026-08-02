package org.app.itassetmanagementsystem.config;

import com.fasterxml.jackson.databind.ObjectMapper;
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