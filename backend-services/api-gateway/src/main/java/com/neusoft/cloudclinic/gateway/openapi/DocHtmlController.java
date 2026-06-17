package com.neusoft.cloudclinic.gateway.openapi;

import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Controller
public class DocHtmlController {

    @GetMapping("/doc.html")
    public Mono<Void> docHtml(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.FOUND);
        exchange.getResponse().getHeaders().setLocation(URI.create("/swagger-ui/doc.html"));
        return exchange.getResponse().setComplete();
    }
}
