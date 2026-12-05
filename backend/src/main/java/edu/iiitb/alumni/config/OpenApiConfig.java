package edu.iiitb.alumni.config;

// TEMPORARY — adds an optional X-User-Email header to every Swagger operation so the
// header-based auth stub can be exercised from the Swagger UI.
// Removed when real Bearer-token security is added in the security module.

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OperationCustomizer userEmailHeaderCustomizer() {
        return (Operation operation, org.springframework.web.method.HandlerMethod handlerMethod) -> {
            Parameter emailHeader = new Parameter()
                    .in("header")
                    .name("X-User-Email")
                    .description("TEMPORARY — paste the authenticated user's e-mail here. "
                            + "Replaced by Bearer token in the security module.")
                    .required(false)
                    .schema(new StringSchema());

            List<Parameter> existing = operation.getParameters();
            boolean alreadyPresent = existing != null && existing.stream()
                    .anyMatch(p -> "X-User-Email".equals(p.getName()));
            if (!alreadyPresent) {
                operation.addParametersItem(emailHeader);
            }
            return operation;
        };
    }
}
