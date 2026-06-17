package com.neusoft.cloudclinic.gateway.filter;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.gateway.support.GatewayExchangeAttributes;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

class TraceIdWebFilterTest {

    @Test
    @DisplayName("缺失 X-Trace-Id 时生成并写入 request/response/attribute")
    void generatesTraceId() {
        TraceIdWebFilter filter = new TraceIdWebFilter();
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/doc.html"));
        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();

        filter.filter(exchange, serverWebExchange -> {
            captured.set(serverWebExchange);
            return Mono.empty();
        }).block();

        String traceId = captured.get().getRequest().getHeaders().getFirst("X-Trace-Id");
        assertThat(traceId).isNotBlank();
        assertThat((String) captured.get().getAttribute(GatewayExchangeAttributes.TRACE_ID)).isEqualTo(traceId);
        assertThat(captured.get().getResponse().getHeaders().getFirst("X-Trace-Id")).isEqualTo(traceId);
    }

    @Test
    @DisplayName("已有 X-Trace-Id 时原样透传")
    void preservesTraceId() {
        TraceIdWebFilter filter = new TraceIdWebFilter();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/patient/me").header("X-Trace-Id", "trace-1"));

        filter.filter(exchange, serverWebExchange -> Mono.empty()).block();

        assertThat(exchange.getResponse().getHeaders().getFirst("X-Trace-Id")).isEqualTo("trace-1");
    }
}
