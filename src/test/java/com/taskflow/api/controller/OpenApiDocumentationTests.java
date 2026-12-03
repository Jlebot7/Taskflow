package com.taskflow.api.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class OpenApiDocumentationTests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void openApiDocsEndpointExposesDocumentedTagsOperationsAndSchemas() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("TaskFlow API"))
                .andExpect(jsonPath("$.info.version").value("v1"))
                .andExpect(jsonPath("$.tags[*].name", hasItem("Categories")))
                .andExpect(jsonPath("$.tags[*].name", hasItem("Tasks")))
                .andExpect(jsonPath("$.tags[*].name", hasItem("Stats")))
                .andExpect(jsonPath("$.tags[*].name", hasItem("Health")))
                .andExpect(jsonPath("$.paths['/api/v1/categories'].get.summary").value("Listar categorías"))
                .andExpect(jsonPath("$.paths['/api/v1/categories'].post.responses['400'].content['application/json'].schema['$ref']").value("#/components/schemas/ErrorResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/categories'].post.responses['409'].content['application/json'].schema['$ref']").value("#/components/schemas/ErrorResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/categories'].post.responses['500'].content['application/json'].schema['$ref']").value("#/components/schemas/ErrorResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/tasks'].get.summary").value("Listar tareas"))
                .andExpect(jsonPath("$.paths['/api/v1/tasks'].post.responses['400'].content['application/json'].schema['$ref']").value("#/components/schemas/ErrorResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/tasks/{id}'].get.responses['404'].content['application/json'].schema['$ref']").value("#/components/schemas/ErrorResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/stats'].get.summary").value("Obtener estadísticas"))
                .andExpect(jsonPath("$.paths['/api/v1/stats'].get.responses['500'].content['application/json'].schema['$ref']").value("#/components/schemas/ErrorResponseDTO"))
                .andExpect(jsonPath("$.paths['/api/v1/health'].get.summary").value("Verificar estado del servicio"))
                .andExpect(jsonPath("$.components.schemas.CategoryRequestDTO.description").exists())
                .andExpect(jsonPath("$.components.schemas.CategoryResponseDTO.description").exists())
                .andExpect(jsonPath("$.components.schemas.TaskRequestDTO.description").exists())
                .andExpect(jsonPath("$.components.schemas.TaskResponseDTO.description").exists())
                .andExpect(jsonPath("$.components.schemas.TaskStatsResponse.description").exists())
                .andExpect(jsonPath("$.components.schemas.ErrorResponseDTO.description").exists())
                .andExpect(jsonPath("$.components.schemas.ErrorResponseDTO.properties.validationErrors").exists());
    }

    @Test
    void swaggerUiEndpointIsAccessible() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }
}
