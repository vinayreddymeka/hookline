package com.hookline.ingest.endpoint;

import static org.assertj.core.api.Assertions.assertThat;

import com.hookline.ingest.TestcontainersConfiguration;
import com.jayway.jsonpath.JsonPath;
import java.util.Base64;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class EndpointApiTest {

    private static final String ACME = "11111111-1111-1111-1111-111111111111";
    private static final String GLOBEX = "22222222-2222-2222-2222-222222222222";

    @Autowired
    private MockMvcTester mvc;

    @Test
    void createReturnsTheEndpointAndItsSecret() throws Exception {
        MvcTestResult result = create(ACME, "https://acme.test/hooks");

        assertThat(result).hasStatus(201);
        assertThat(result).bodyJson().extractingPath("$.status").isEqualTo("ACTIVE");
        assertThat(result).hasHeader("Location", "/v1/endpoints/" + read(result, "$.id"));
        assertThat(Base64.getDecoder().decode(read(result, "$.secret"))).hasSize(24);
    }

    @Test
    void theSecretIsNeverShownAgain() throws Exception {
        String id = read(create(ACME, "https://acme.test/hooks"), "$.id");

        assertThat(get(ACME, "/v1/endpoints/" + id)).hasStatusOk().bodyText().doesNotContain("secret");
        assertThat(get(ACME, "/v1/endpoints")).hasStatusOk().bodyText().contains(id).doesNotContain("secret");
    }

    @Test
    void anotherTenantsEndpointIsNotFound() throws Exception {
        String id = read(create(ACME, "https://acme.test/hooks"), "$.id");

        MvcTestResult result = get(GLOBEX, "/v1/endpoints/" + id);

        assertThat(result).hasStatus(404).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
    }

    @Test
    void theListHoldsOnlyThisTenantsEndpointsInPages() {
        create(ACME, "https://acme.test/1");
        create(ACME, "https://acme.test/2");
        create(GLOBEX, "https://globex.test/1");

        MvcTestResult result = get(ACME, "/v1/endpoints?size=1&sort=url");

        assertThat(result).bodyJson().extractingPath("$.page.totalElements").isEqualTo(2);
        assertThat(result).bodyJson().extractingPath("$.content[*].url").asArray()
                .containsExactly("https://acme.test/1");
    }

    @Test
    void badRequestsGet400() {
        assertThat(create(ACME, "")).hasStatus(400);
        assertThat(create(UUID.randomUUID().toString(), "https://acme.test/hooks")).hasStatus(400);
        assertThat(get(ACME, "/v1/endpoints?sort=secret")).hasStatus(400);
        assertThat(mvc.get().uri("/v1/endpoints")).hasStatus(400);
    }

    // Fails until EndpointUrl checks its value
    @Test
    void aUrlThatIsNotHttpsGets400() {
        assertThat(create(ACME, "http://example.com/hooks")).hasStatus(400)
                .hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
    }

    private MvcTestResult create(String tenant, String url) {
        return mvc.post().uri("/v1/endpoints").header("X-Tenant-Id", tenant)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"url\": \"%s\", \"description\": \"test\"}".formatted(url))
                .exchange();
    }

    private MvcTestResult get(String tenant, String uri) {
        return mvc.get().uri(uri).header("X-Tenant-Id", tenant).exchange();
    }

    private String read(MvcTestResult result, String path) throws Exception {
        return JsonPath.read(result.getResponse().getContentAsString(), path);
    }
}
