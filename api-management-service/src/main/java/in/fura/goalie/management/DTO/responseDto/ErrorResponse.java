package in.fura.goalie.management.DTO.responseDto;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;


@Getter
@AllArgsConstructor
public class ErrorResponse {
   public int status;
   public String message;
   public Map<String,String> errors;
   public LocalDateTime timestamp;
}
