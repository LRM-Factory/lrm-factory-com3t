package com.senolys.com3t.model.repository;

import com.senolys.com3t.model.JobStatus;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

@Hidden
public interface JobStatusRepository extends CrudRepository<JobStatus, Long> {

	List<JobStatus> findAllByProjectIdOrderByStartedAtAsc(String projectId);
	JobStatus findFirstByProjectIdOrderByStartedAtDesc(String projectId);

	List<JobStatus> findAllByOrderByStartedAtAsc();
}
