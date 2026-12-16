package com.andaru.ecommerce.gateway;

import java.util.Set;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Configuration
class StorefrontRoutes {

    private static final Set<String> PAGES =
            Set.of("index", "product", "search", "cart", "checkout", "orders", "order", "account", "seller", "admin");

    @Bean
    RouterFunction<ServerResponse> storefrontPages() {
        var index = new ClassPathResource("static/index.html");
        return RouterFunctions.route()
                .GET("/", request -> html(index))
                .GET("/index.html", request -> html(index))
                .GET("/{page}.html", request -> {
                    var page = request.pathVariable("page");
                    if (!PAGES.contains(page)) {
                        return ServerResponse.notFound().build();
                    }
                    var file = new ClassPathResource("static/" + page + ".html");
                    if (!file.exists()) {
                        return ServerResponse.notFound().build();
                    }
                    return html(file);
                })
                .resources("/css/**", new ClassPathResource("static/css/"))
                .resources("/js/**", new ClassPathResource("static/js/"))
                .build();
    }

    private static Mono<ServerResponse> html(ClassPathResource file) {
        return ServerResponse.ok().contentType(MediaType.TEXT_HTML).bodyValue(file);
    }
}
