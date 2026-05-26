package btvn.it211_ss10_ex4.dto;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ErrorResponse {
    private int status;
    private String errorCode;
    private String message;
}