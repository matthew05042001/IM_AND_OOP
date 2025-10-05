public class Course {
    private int courseId;
    private String code;
    private String title;
    private int units;
    private Professor professor; // may be null

    public Course(int courseId, String code, String title, int units, Professor professor) {
        this.courseId = courseId;
        this.code = code;
        this.title = title;
        this.units = units;
        this.professor = professor;
    }

    public int getCourseId() { return courseId; }
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public int getUnits() { return units; }
    public Professor getProfessor() { return professor; }
}
