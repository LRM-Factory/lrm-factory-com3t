package com.senolys.com3t.service;

import com.senolys.com3t.model.Job;
import com.senolys.com3t.model.JobStatus;
import com.senolys.com3t.model.repository.JobStatusRepository;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class JobStatusService {

	@Autowired
	private JobStatusRepository repository;

	private static final Logger logger = LoggerFactory.getLogger(JobStatusService.class);


	/**
	 * Save in db that a new job was created.
	 * @param projectId
	 * @param job
	 * @return
	 */
	public Long newJob(String projectId, Job job){
		JobStatus jobStatus = new JobStatus();
		jobStatus.setProjectId(projectId);
		jobStatus.setJob(job.name());
		return repository.save(jobStatus).getId();
	}

	/**
	 * Get all jobs sorted by creation date ASC
	 * @return
	 */
	public List<JobStatus> getAll(){
		List<JobStatus> list = repository.findAllByOrderByStartedAtAsc();
		return list;
	}

	/**
	 * Get all jobs of this project, sorted by creation date ASC
	 * @param projectId
	 * @return
	 */
	public List<JobStatus> getByProject(String projectId){
		List<JobStatus> list = repository.findAllByProjectIdOrderByStartedAtAsc(projectId);
		return list;
	}

	/**
	 * Get last created job of this project
	 * @param projectId
	 * @return
	 */
	public JobStatus getLastByProject(String projectId){
		return repository.findFirstByProjectIdOrderByStartedAtDesc(projectId);
	}


	/**
	 * Save in db that the job successfully completed, along with some info
	 * @param id
	 * @param message
	 */
	public void completeJob(Long id, String message){
		Optional<JobStatus> opt = repository.findById(id);
		if(opt.isPresent()){
			JobStatus job = opt.get();
			job.setStatus(JobStatus.Status.SUCCESS);
			job.setMessage(StringUtils.left(message, 10000));
			job.setEndedAt(LocalDateTime.now());
			repository.save(job);
		}
	}

	/**
	 * Save in db that the job failed, along with some info about the reasons leading to the failure
	 * @param id
	 * @param message
	 * @param reason
	 */
	public void failJob(Long id, String message, String reason){
		Optional<JobStatus> opt = repository.findById(id);
		if(opt.isPresent()){
			JobStatus job = opt.get();
			job.setStatus(JobStatus.Status.ERROR);
			job.setMessage(StringUtils.left(message, 10000));
			job.setEndedAt(LocalDateTime.now());
			job.setReason(StringUtils.left(reason, 10000));
			repository.save(job);

			logger.error(String.format("Fail on project %s during %s", job.getProjectId(), job.getJob()));
			logger.error(String.format("Message: %s", message));
			logger.error(String.format("Stacktrace: %s",reason));
		}

	}


	public JobStatus getOne(Long id) {
		return repository.findById(id).orElse(null);
	}
}
