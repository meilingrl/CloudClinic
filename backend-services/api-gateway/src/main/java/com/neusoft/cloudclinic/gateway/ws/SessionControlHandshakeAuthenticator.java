package com.neusoft.cloudclinic.gateway.ws;

import com.neusoft.cloudclinic.gateway.auth.GatewayJwtClaims;
import com.neusoft.cloudclinic.gateway.auth.GatewayJwtVerifier;
import com.neusoft.cloudclinic.gateway.auth.GatewayTokenExtractor;
import com.neusoft.cloudclinic.gateway.filter.TraceIdWebFilter;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.WebSocketSession;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class SessionControlHandshakeAuthenticator {

    private final GatewayTokenExtractor tokenExtractor;
    private final GatewayJwtVerifier jwtVerifier;

    public SessionControlHandshakeAuthenticator(GatewayTokenExtractor tokenExtractor, GatewayJwtVerifier jwtVerifier) {
        this.tokenExtractor = tokenExtractor;
        this.jwtVerifier = jwtVerifier;
    }

    public SessionControlHandshakeContext authenticate(WebSocketSession session) {
        URI uri = session.getHandshakeInfo().getUri();
        HttpHeaders headers = session.getHandshakeInfo().getHeaders();
        String rawToken = tokenExtractor.extract(uri, headers).orElseThrow();
        GatewayJwtClaims claims = jwtVerifier.verify(rawToken);
        return new SessionControlHandshakeContext(
                claims,
                rawToken,
                resolveClientSessionId(uri),
                resolveTraceId(headers));
    }

    public String resolveClientSessionId(URI uri) {
        String value = UriComponentsBuilder.fromUri(uri).build().getQueryParams().getFirst("clientSessionId");
        return value == null || value.isBlank() ? UUID.randomUUID().toString() : value.trim();
    }

    public String resolveTraceId(HttpHeaders headers) {
        String traceId = headers.getFirst(TraceIdWebFilter.TRACE_ID_HEADER);
        return traceId == null || traceId.isBlank() ? UUID.randomUUID().toString() : traceId.trim();
    }
}
