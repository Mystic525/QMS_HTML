package com.qms.modules.processflow;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Phase 3 Quality Loop(공정흐름도 -> PFMEA / 관리계획서) 엔드투엔드 검증.
 * 실제 HTTP 호출(로그인 -> 기준정보 등록 -> 버전/스텝 -> 승인 전이 -> FMEA/관리계획서 항목)로
 * 컨트롤러-서비스-레포지토리-DB(H2, MySQL 모드)-RBAC 배선을 통째로 확인한다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ProcessQualityLoopIntegrationTest {

    @org.springframework.beans.factory.annotation.Autowired
    private TestRestTemplate rest;

    private final ObjectMapper mapper = new ObjectMapper();
    private String token;

    @BeforeEach
    void login() throws Exception {
        var loginReq = mapper.createObjectNode().put("username", "admin").put("password", "admin1234!");
        ResponseEntity<String> res = rest.postForEntity("/api/auth/login", entity(loginReq, null), String.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        token = data(res).get("accessToken").asText();
    }

    @Test
    void fullChainFromProcessVersionToFmeaAndControlPlan() throws Exception {
        long suffix = System.nanoTime();

        // 1) 기준정보: 고객 -> 제품 -> 고객품번
        long customerId = postJson("/api/masterdata/customers",
                mapper.createObjectNode().put("code", "OEM" + suffix).put("name", "테스트OEM"))
                .get("id").asLong();

        long productId = postJson("/api/masterdata/products",
                mapper.createObjectNode().put("internalCode", "PRD" + suffix).put("name", "테스트부품"))
                .get("id").asLong();

        var cpReq = mapper.createObjectNode();
        cpReq.put("productId", productId).put("customerId", customerId)
                .put("customerPartNo", "CP" + suffix).put("customerPartName", "테스트품번");
        long customerPartId = postJson("/api/masterdata/parts", cpReq).get("id").asLong();

        // 2) 공정흐름도 버전 생성 + 승인 전이
        var pvReq = mapper.createObjectNode();
        pvReq.put("customerPartId", customerPartId).put("version", "A").put("changeReason", "신규 공정 설계");
        JsonNode pv = postJson("/api/process-flow/versions", pvReq);
        long processVersionId = pv.get("id").asLong();
        assertThat(pv.get("status").asText()).isEqualTo("DRAFT");

        transit("/api/process-flow/versions/" + processVersionId + "/transit", "UNDER_REVIEW");
        JsonNode approved = transit("/api/process-flow/versions/" + processVersionId + "/transit", "APPROVED");
        assertThat(approved.get("status").asText()).isEqualTo("APPROVED");

        // 3) 공정 스텝 생성
        var stepReq = mapper.createObjectNode();
        stepReq.put("processVersionId", processVersionId).put("stepNo", 10)
                .put("stepName", "사출 성형").put("stepType", "MACHINING");
        long stepId = postJson("/api/process-flow/steps", stepReq).get("id").asLong();

        // 4) PFMEA 생성 + 항목 추가 -> RPN 서버 계산 검증
        var fmeaReq = mapper.createObjectNode();
        fmeaReq.put("processVersionId", processVersionId).put("version", "A");
        long fmeaId = postJson("/api/fmea", fmeaReq).get("id").asLong();

        var itemReq = mapper.createObjectNode();
        itemReq.put("fmeaId", fmeaId).put("processStepId", stepId)
                .put("failureMode", "치수 불량").put("severity", 7)
                .put("occurrence", 4).put("detection", 3);
        JsonNode item = postJson("/api/fmea/items", itemReq);
        assertThat(item.get("rpn").asInt()).isEqualTo(7 * 4 * 3);

        // 5) 관리계획서 생성 + 항목 추가
        var cpPlanReq = mapper.createObjectNode();
        cpPlanReq.put("processVersionId", processVersionId).put("version", "A");
        long controlPlanId = postJson("/api/control-plan", cpPlanReq).get("id").asLong();

        var cpItemReq = mapper.createObjectNode();
        cpItemReq.put("controlPlanId", controlPlanId).put("processStepId", stepId)
                .put("characteristic", "두께").put("specification", "2.0±0.1mm")
                .put("controlMethod", "SPC").put("frequency", "매 LOT");
        JsonNode cpItem = postJson("/api/control-plan/items", cpItemReq);
        assertThat(cpItem.get("characteristic").asText()).isEqualTo("두께");

        // 6) 다른 공정버전의 스텝을 참조하면 거부되어야 한다(무결성 검증)
        var pv2Req = mapper.createObjectNode();
        pv2Req.put("customerPartId", customerPartId).put("version", "B");
        long otherVersionId = postJson("/api/process-flow/versions", pv2Req).get("id").asLong();
        var otherStepReq = mapper.createObjectNode();
        otherStepReq.put("processVersionId", otherVersionId).put("stepNo", 10).put("stepName", "다른 공정");
        long otherStepId = postJson("/api/process-flow/steps", otherStepReq).get("id").asLong();

        var mismatchReq = mapper.createObjectNode();
        mismatchReq.put("fmeaId", fmeaId).put("processStepId", otherStepId)
                .put("failureMode", "x").put("severity", 1).put("occurrence", 1).put("detection", 1);
        ResponseEntity<String> mismatchRes = rest.exchange("/api/fmea/items", HttpMethod.POST,
                entity(mismatchReq, token), String.class);
        assertThat(mismatchRes.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    private JsonNode postJson(String path, Object body) throws Exception {
        ResponseEntity<String> res = rest.exchange(path, HttpMethod.POST, entity(body, token), String.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        return data(res);
    }

    private JsonNode transit(String path, String toStatus) throws Exception {
        var body = mapper.createObjectNode().put("toStatus", toStatus).put("comment", toStatus + " 전이");
        ResponseEntity<String> res = rest.exchange(path, HttpMethod.POST, entity(body, token), String.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        return data(res);
    }

    private JsonNode data(ResponseEntity<String> res) throws Exception {
        JsonNode root = mapper.readTree(res.getBody());
        assertThat(root.get("success").asBoolean()).isTrue();
        return root.get("data");
    }

    private <T> HttpEntity<T> entity(T body, String bearerToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (bearerToken != null) {
            headers.setBearerAuth(bearerToken);
        }
        return new HttpEntity<>(body, headers);
    }
}
