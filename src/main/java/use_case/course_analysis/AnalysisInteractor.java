package use_case.course_analysis;

import entity.Student;
import entity.StudentFactory;
import java.util.ArrayList;

/** The Course Analysis Interactor. */
public class AnalysisInteractor implements AnalysisInputBoundary {
  private final AnalysisDataAccessInterface userDataAccessObject;
  private final SkillDataAccessInterface skillDataAccessObject;
  private final AnalysisOutputBoundary userPresenter;
  private final StudentFactory studentFactory;

  /** Creates an interactor with the given data access objects and presenter. */
  public AnalysisInteractor(
          AnalysisDataAccessInterface userDataAccessInterface,
          SkillDataAccessInterface skillDataAccessInterface,
          AnalysisOutputBoundary analysisOutputBoundary,
          StudentFactory studentFactory) {
    this.userDataAccessObject = userDataAccessInterface;
    this.skillDataAccessObject = skillDataAccessInterface;
    this.userPresenter = analysisOutputBoundary;
    this.studentFactory = studentFactory;
  }

  @Override
  public void execute(AnalysisInputData analysisInputData) {
    Student student = skillDataAccessObject.get(analysisInputData.getUsername());
    if (student == null) {
      userPresenter.prepareFailView("Please log in first.");
    } else if (student.getCourses().isEmpty()) {
      userPresenter.prepareFailView("Course list cannot be empty");
    } else {

      userPresenter.prepareSuccessView(new AnalysisOutputData(new ArrayList(withLoading(student.getSkills()))));

      new Thread(() -> {
        try {
          ArrayList<String> skills = new ArrayList<>(student.getSkills());
          for (String code : student.getCourses()) {

            String description = userDataAccessObject.getCourseDescription(code);

            for (String skill : userDataAccessObject.getSkill(description)) {
              if (!skills.contains(skill)) {
                skills.add(skill);
              }
            }

            final Student updatedStudent =
                    studentFactory.create(
                            student.getName(),
                            student.getPassword(),
                            student.getCourses(),
                            new ArrayList<>(skills),
                            student.getJobGroups());

            skillDataAccessObject.changeSkills(updatedStudent);

            userPresenter.prepareSuccessView(new AnalysisOutputData(withLoading(updatedStudent.getSkills())));
          }

          Student finalStudent = skillDataAccessObject.get(analysisInputData.getUsername());
          userPresenter.prepareSuccessView(new AnalysisOutputData(new ArrayList<>(finalStudent.getSkills())));

        } catch (RuntimeException e) {

          userPresenter.prepareFailView("Could not analyze skills: " + e.getMessage());

        }
      }).start();
    }
  }

  private ArrayList<String> withLoading(java.util.List<String> skills) {
    ArrayList<String> list = new ArrayList<>(skills);
    list.add("Loading Skills...");
    return list;
  }

  @Override
  public void switchToLoggedInView() {
    userPresenter.switchToLoggedInView();
  }
}
