package interface_adapter.job_filter;

import java.util.List;

/** The state for the Job Filter View Model. */
public class JobFilterViewModelState {
  private final List<JobFilterViewModelData> jobs;
  private final String errorMessage;

  JobFilterViewModelState(List<JobFilterViewModelData> jobs, String errorMessage) {
    this.jobs = List.copyOf(jobs);
    this.errorMessage = errorMessage;
  }

  public List<JobFilterViewModelData> getJobs() {
    return jobs;
  }

  public String getErrorMessage() {
    return errorMessage;
  }
}
