package com.duru.railway.common.config;

import java.util.List;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;

/*
 * Swagger sayfasının ayarları.
 * Giriş (login) adresi Spring Security'nin kendi filtresi olduğu için controller'larda yok;
 * Swagger'dan da giriş yapılabilsin diye onu buraya elle ekliyoruz.
 */
@Configuration
public class OpenApiConfig {

    private static final String AUTH_TAG = "auth-controller";

    @Bean
    public OpenApiCustomizer railwayOpenApiCustomizer() {
        return openApi -> {
            openApi.setInfo(new Info()
                    .title("Rayla - Railway Ticket Reservation API")
                    .version("1.0")
                    .description("Önce **POST /api/auth/login** ile giriş yapın "
                            + "(admin: admin@railway.com / admin123). Giriş oturumu tarayıcıda tutulur, "
                            + "sonraki tüm \"Try it out\" istekleri bu oturumla çalışır. "
                            + "/api/admin/** adresleri sadece yöneticiye açıktır."));

            openApi.getPaths().addPathItem("/api/auth/login", new PathItem().post(loginOperation()));
            openApi.getPaths().addPathItem("/api/auth/logout", new PathItem().post(logoutOperation()));
        };
    }

    private Operation loginOperation() {
        ObjectSchema form = new ObjectSchema();
        form.addProperty("email", new StringSchema().example("admin@railway.com"));
        form.addProperty("password", new StringSchema().example("admin123"));
        form.setRequired(List.of("email", "password"));

        return new Operation()
                .addTagsItem(AUTH_TAG)
                .summary("Giriş yap (e-posta + şifre)")
                .requestBody(new RequestBody().required(true).content(new Content()
                        .addMediaType("application/x-www-form-urlencoded", new MediaType().schema(form))))
                .responses(new ApiResponses()
                        .addApiResponse("200", new ApiResponse().description("Giriş başarılı"))
                        .addApiResponse("401", new ApiResponse().description("E-posta veya şifre hatalı")));
    }

    private Operation logoutOperation() {
        return new Operation()
                .addTagsItem(AUTH_TAG)
                .summary("Çıkış yap")
                .responses(new ApiResponses()
                        .addApiResponse("200", new ApiResponse().description("Çıkış yapıldı")));
    }
}
