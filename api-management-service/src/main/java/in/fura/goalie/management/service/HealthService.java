package in.fura.goalie.management.service;

import in.fura.goalie.management.DTO.responseDto.HealthResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HealthService {

    private final JdbcTemplate jdbcTemplate;

    public String getHealth(){
         String databaseStatus = "DOWN";

         try {
           Integer result = jdbcTemplate.queryForObject("select 1",Integer.class);
           if(Integer.valueOf(1).equals(result)){
               databaseStatus = "UP";
           }
         } catch (Exception e) {
             System.out.println("postgres health check up failed" + e.getMessage());
         }
         return databaseStatus;
    }

}
