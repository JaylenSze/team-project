package interface_adapter.job_filter;

/** One job row displayed by the filter view. */
public record JobFilterViewModelData(
    int id, String title, String company, String locations, String date, String salary) {}
