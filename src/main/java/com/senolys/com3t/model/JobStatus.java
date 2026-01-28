package com.senolys.com3t.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobStatus {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@NotNull
	private String projectId;

	private String job;

	@NotNull
	private LocalDateTime startedAt = LocalDateTime.now();

	private LocalDateTime endedAt;

	@NotNull
	private Status status = Status.RUNNING;

	@Column(length = 10000)
	private String message;

	@Column(length = 10000)
	private String reason;


	public enum Status {RUNNING, SUCCESS, ERROR}
}
