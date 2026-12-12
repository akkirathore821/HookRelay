package com.hookrelay.loadbalancer;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/events")
public class EventProxyController {

    private final RestClient restClient;

    public EventProxyController(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    @GetMapping("/test/load")
    public ResponseEntity<String> testLoadBalancer() {

        return restClient.get()
                .uri("http://event-service/api/v1/events/test/load")
                .exchange((request, response) -> {

                    String body = StreamUtils.copyToString(
                            response.getBody(),
                            StandardCharsets.UTF_8
                    );

                    return ResponseEntity
                            .status(response.getStatusCode())
                            .contentType(
                                    response.getHeaders().getContentType()
                                            != null
                                            ? response.getHeaders().getContentType()
                                            : MediaType.TEXT_PLAIN
                            )
                            .body(body);
                });
    }

    // 1. Create Event
    @PostMapping
    public ResponseEntity<String> createEvent(
            @RequestBody byte[] requestBody,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestHeader(
                    value = HttpHeaders.CONTENT_TYPE,
                    required = false
            ) MediaType contentType
    ) {

        return restClient.post()
                .uri("http://event-service/api/v1/events")
                .contentType(
                        contentType != null
                                ? contentType
                                : MediaType.APPLICATION_JSON
                )
                .header("Idempotency-Key", idempotencyKey)
                .body(requestBody)
                .exchange((request, response) -> {

                    String responseBody =
                            response.bodyTo(String.class);

                    return ResponseEntity
                            .status(response.getStatusCode())
                            .contentType(
                                    response.getHeaders().getContentType()
                                            != null
                                            ? response.getHeaders().getContentType()
                                            : MediaType.APPLICATION_JSON
                            )
                            .body(responseBody);
                });
    }


    // 2. Get Event By ID
    @GetMapping("/{eventId}")
    public ResponseEntity<String> getEvent(
            @PathVariable UUID eventId,
            @RequestParam UUID tenantId
    ) {

        return restClient.get()
                .uri(
                        UriComponentsBuilder
                                .fromUriString(
                                        "http://event-service/api/v1/events/{eventId}"
                                )
                                .queryParam("tenantId", tenantId)
                                .buildAndExpand(eventId)
                                .encode()
                                .toUri()
                )
                .exchange((request, response) -> {

                    String responseBody =
                            response.bodyTo(String.class);

                    return ResponseEntity
                            .status(response.getStatusCode())
                            .contentType(
                                    response.getHeaders().getContentType()
                                            != null
                                            ? response.getHeaders().getContentType()
                                            : MediaType.APPLICATION_JSON
                            )
                            .body(responseBody);
                });
    }


    // 3. Get All Events (Pagination + Filters)
    @GetMapping
    public ResponseEntity<String> getEvents(
            @RequestParam MultiValueMap<String, String> queryParams
    ) {

        return restClient.get()
                .uri(
                        UriComponentsBuilder
                                .fromUriString(
                                        "http://event-service/api/v1/events"
                                )
                                .queryParams(queryParams)
                                .build()
                                .encode()
                                .toUri()
                )
                .exchange((request, response) -> {

                    String responseBody =
                            response.bodyTo(String.class);

                    return ResponseEntity
                            .status(response.getStatusCode())
                            .contentType(
                                    response.getHeaders().getContentType()
                                            != null
                                            ? response.getHeaders().getContentType()
                                            : MediaType.APPLICATION_JSON
                            )
                            .body(responseBody);
                });
    }
}