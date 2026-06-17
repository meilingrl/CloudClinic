package com.neusoft.cloudclinic.patient.infrastructure.catalog;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.patient.config.CatalogClientProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Component
public class CatalogClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public CatalogClient(@Qualifier("catalogRestClient") RestClient catalogRestClient, CatalogClientProperties properties,
            ObjectMapper objectMapper) {
        this.restClient = catalogRestClient;
        this.objectMapper = objectMapper;
    }

    public List<CatalogDepartmentSnapshot> listDepartments(String traceId) {
        return fetchList("/api/catalog/departments", traceId, CatalogDepartmentSnapshot.class);
    }

    public List<CatalogDoctorSnapshot> listDoctors(Long departmentId, String traceId) {
        return fetchList("/api/doctor/list?departmentId=" + departmentId, traceId, CatalogDoctorSnapshot.class);
    }

    private <T> List<T> fetchList(String path, String traceId, Class<T> type) {
        try {
            String response = restClient.get().uri(path)
                    .header("X-Trace-Id", traceId == null ? "" : traceId)
                    .retrieve()
                    .body(String.class);
            return parseDataList(response, type);
        } catch (RestClientException | IOException | IllegalArgumentException e) {
            return Collections.emptyList();
        }
    }

    private <T> List<T> parseDataList(String responseBody, Class<T> type) throws IOException {
        if (responseBody == null || responseBody.isBlank()) {
            return Collections.emptyList();
        }
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode data = root.get("data");
        if (data == null || data.isNull()) {
            return Collections.emptyList();
        }
        JsonNode listNode = resolveListNode(data);
        if (listNode == null || !listNode.isArray()) {
            return Collections.emptyList();
        }
        return objectMapper.readerForListOf(type).readValue(listNode);
    }

    private JsonNode resolveListNode(JsonNode data) {
        if (data.isArray()) {
            return data;
        }
        for (String fieldName : List.of("records", "content", "items", "list")) {
            JsonNode node = data.get(fieldName);
            if (node != null && node.isArray()) {
                return node;
            }
        }
        return null;
    }

    public record CatalogDepartmentSnapshot(Long departmentId, String name, String description, String triageKeywords) {
    }

    public record CatalogDoctorSnapshot(Long doctorProfileId, Long staffId, String doctorName, Long departmentId,
            String departmentName, String title, String specialty, BigDecimal registrationFee, Boolean canRegister) {
    }
}
