package dev.damda.global.openapi;

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.web.method.HandlerMethod;

public class OpenApiConfigTest {

    @Test
    @DisplayName("없는 에러 코드 이름을 적으면 계약 만들기가 멈춘다")
    void unknownErrorCode_stops() throws NoSuchMethodException {
        OperationCustomizer customizer = new OpenApiConfig().errorCodesCustomizer();
        Operation operation = new Operation().responses(new ApiResponses());
        HandlerMethod handlerMethod = new HandlerMethod(new WrongNameController(), "wrongName");

        Assertions.assertThatThrownBy(() -> customizer.customize(operation, handlerMethod))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("TEMPLATE_NOT_FOND");
    }

    static class WrongNameController {

        @ErrorCodes("TEMPLATE_NOT_FOND")
        public void wrongName() {}
    }
}
