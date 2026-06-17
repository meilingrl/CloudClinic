package com.neusoft.cloudclinic.patient.infrastructure.catalog;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.patient.config.CatalogClientProperties;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class CatalogClientTest {

    private MockRestServiceServer server;
    private CatalogClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://catalog-service:8102");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new CatalogClient(builder.build(), new CatalogClientProperties(), new ObjectMapper());
    }

    @Test
    void listDepartmentsParsesDataArray() {
        expect("/api/catalog/departments", "{\"code\":\"SUCCESS\",\"data\":[{\"departmentId\":1,\"name\":\"内科\",\"description\":\"内科\",\"triageKeywords\":\"发热\"}]}");

        List<CatalogClient.CatalogDepartmentSnapshot> result = client.listDepartments(null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("内科");
    }

    @Test
    void listDepartmentsParsesRecordsWrapper() {
        expect("/api/catalog/departments", "{\"code\":\"SUCCESS\",\"data\":{\"records\":[{\"departmentId\":1,\"name\":\"内科\"}]}}");
        assertThat(client.listDepartments(null)).hasSize(1);
    }

    @Test
    void listDepartmentsParsesContentWrapper() {
        expect("/api/catalog/departments", "{\"code\":\"SUCCESS\",\"data\":{\"content\":[{\"departmentId\":1,\"name\":\"内科\"}]}}");
        assertThat(client.listDepartments(null)).hasSize(1);
    }

    @Test
    void listDepartmentsParsesItemsWrapper() {
        expect("/api/catalog/departments", "{\"code\":\"SUCCESS\",\"data\":{\"items\":[{\"departmentId\":1,\"name\":\"内科\"}]}}");
        assertThat(client.listDepartments(null)).hasSize(1);
    }

    @Test
    void listDepartmentsParsesListWrapper() {
        expect("/api/catalog/departments", "{\"code\":\"SUCCESS\",\"data\":{\"list\":[{\"departmentId\":1,\"name\":\"内科\"}]}}");
        assertThat(client.listDepartments(null)).hasSize(1);
    }

    @Test
    void listDepartmentsReturnsEmptyOnException() {
        server.expect(once(), requestTo("http://catalog-service:8102/api/catalog/departments"))
                .andRespond(withServerError());
        assertThat(client.listDepartments(null)).isEmpty();
    }

    @Test
    void listDepartmentsReturnsEmptyOnNullResponse() {
        expect("/api/catalog/departments", "");
        assertThat(client.listDepartments(null)).isEmpty();
    }

    @Test
    void listDoctorsParsesDataArray() {
        expect("/api/doctor/list?departmentId=1",
                "{\"code\":\"SUCCESS\",\"data\":[{\"doctorProfileId\":1,\"staffId\":2,\"doctorName\":\"王医生\",\"departmentId\":1,\"departmentName\":\"内科\"}]}");

        List<CatalogClient.CatalogDoctorSnapshot> result = client.listDoctors(1L, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).doctorName()).isEqualTo("王医生");
    }

    @Test
    void listDoctorsReturnsEmptyOnException() {
        server.expect(once(), requestTo("http://catalog-service:8102/api/doctor/list?departmentId=1"))
                .andRespond(withServerError());
        assertThat(client.listDoctors(1L, null)).isEmpty();
    }

    private void expect(String path, String body) {
        server.expect(once(), requestTo("http://catalog-service:8102" + path))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("X-Trace-Id", ""))
                .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
    }
}
