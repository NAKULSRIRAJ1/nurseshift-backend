package com.shiftassistant.shift_backend.repository;

import com.shiftassistant.shift_backend.model.ShiftReport;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
public interface ShiftReportRepository extends MongoRepository<ShiftReport, String> {
	List<ShiftReport> findByAssignedTo(String assignedTo);
}