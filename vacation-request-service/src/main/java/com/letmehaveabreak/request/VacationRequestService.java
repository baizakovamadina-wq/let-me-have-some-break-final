package com.letmehaveabreak.request;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class VacationRequestService {

    private final VacationRequestRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public VacationRequestService(
            VacationRequestRepository repository,
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {

        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public VacationRequest createRequest(VacationRequest request) {

        if (request.getEmployeeId() == null ||
                request.getEmployeeId() <= 0 ||
                request.getStartDate() == null ||
                request.getEndDate() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Employee ID and vacation dates are required"
            );
        }

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End date cannot be before start date"
            );
        }

        int days = Math.toIntExact(
                ChronoUnit.DAYS.between(
                        request.getStartDate(),
                        request.getEndDate()
                ) + 1
        );

        request.setDays(days);
        request.setStatus("PENDING");

        VacationRequest savedRequest = repository.save(request);

        VacationRequestedEvent event = new VacationRequestedEvent(
                savedRequest.getId(),
                savedRequest.getEmployeeId(),
                savedRequest.getStartDate(),
                savedRequest.getEndDate(),
                savedRequest.getDays()
        );

        try {
            String message = objectMapper.writeValueAsString(event);

            kafkaTemplate.send(
                    "vacation-requested",
                    savedRequest.getEmployeeId().toString(),
                    message
            ).get();

            System.out.println("VacationRequestedEvent sent: " + message);

        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Request saved, but Kafka publishing failed",
                    e
            );
        }

        return savedRequest;
    }

    public List<VacationRequest> getAllRequests() {
        return repository.findAll();
    }

    public VacationRequest getRequestById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vacation request not found"
                ));
    }

    public List<VacationRequest> getRequestsByEmployee(Long employeeId) {
        return repository.findByEmployeeId(employeeId);
    }

    public List<VacationRequest> getRequestsByStatus(String status) {
        return repository.findByStatus(status);
    }
}