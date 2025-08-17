package net.javaguides.employeeservice.service.impl;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.AllArgsConstructor;
import net.javaguides.employeeservice.dto.ApiResponseDto;
import net.javaguides.employeeservice.dto.DepartmentDto;
import net.javaguides.employeeservice.dto.EmployeeDto;
import net.javaguides.employeeservice.entity.Employee;
import net.javaguides.employeeservice.mapper.EmployeeMapper;
import net.javaguides.employeeservice.repository.EmployeeRepository;
import net.javaguides.employeeservice.service.ApiClient;
import net.javaguides.employeeservice.service.EmployeeService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@AllArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {
    private EmployeeRepository employeeRepository;
    private ApiClient apiClient;
    //private RestTemplate restTemplate;
    //private WebClient webClient;
    @Override
    public EmployeeDto saveEmployee(EmployeeDto employeeDto) {
        Employee savedEmployee=employeeRepository.save(EmployeeMapper.MAPPER.mapToEmployee(employeeDto));
        return EmployeeMapper.MAPPER.mapToEmployeeDto(savedEmployee);
    }
    @CircuitBreaker(name="${spring.application.name}",fallbackMethod = "getDefaultDepartment")
    @Override
    public ApiResponseDto getById(Long id) {
        Employee employee=employeeRepository.findById(id).get();
//        ********REST Template*********
//        ResponseEntity<DepartmentDto> responseEntity  =restTemplate.getForEntity("http://localhost:8080/api/departments/"+employee.getDepartmentCode(), DepartmentDto.class);
//        DepartmentDto departmentDto=responseEntity.getBody();

//        *******Web flux*******
//        DepartmentDto departmentDto=webClient.get()
//                .uri("http://localhost:8080/api/departments/"+employee.getDepartmentCode())
//                .retrieve()
//                .bodyToMono(DepartmentDto.class)
//                .block();
        DepartmentDto departmentDto=apiClient.getByDepartmentCode(employee.getDepartmentCode());// ******** Open Feign CLient*********
        ApiResponseDto apiResponseDto=new ApiResponseDto();
        apiResponseDto.setEmployee(EmployeeMapper.MAPPER.mapToEmployeeDto(employee));
        apiResponseDto.setDepartment(departmentDto);
        return apiResponseDto;
    }
    public ApiResponseDto getDefaultDepartment(Long id) {
        Employee employee=employeeRepository.findById(id).get();
//        ********REST Template*********
//        ResponseEntity<DepartmentDto> responseEntity  =restTemplate.getForEntity("http://localhost:8080/api/departments/"+employee.getDepartmentCode(), DepartmentDto.class);
//        DepartmentDto departmentDto=responseEntity.getBody();

//        *******Web flux*******
//        DepartmentDto departmentDto=webClient.get()
//                .uri("http://localhost:8080/api/departments/"+employee.getDepartmentCode())
//                .retrieve()
//                .bodyToMono(DepartmentDto.class)
//                .block();
        DepartmentDto departmentDto=new DepartmentDto();
        departmentDto.setDepartmentName("R&D");
        departmentDto.setDepartmentDescription("Research and Development department");
        departmentDto.setDepartmentCode("RD001");
        ApiResponseDto apiResponseDto=new ApiResponseDto();
        apiResponseDto.setEmployee(EmployeeMapper.MAPPER.mapToEmployeeDto(employee));
        apiResponseDto.setDepartment(departmentDto);
        return apiResponseDto;
    }

}
