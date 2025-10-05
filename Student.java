public class Student {
    private int studentId;
    private int userId;
    private String name;
    private int yearLevel;

    public Student(int studentId, int userId, String name, int yearLevel) {
        this.studentId = studentId;
        this.userId = userId;
        this.name = name;
        this.yearLevel = yearLevel;
    }

    public int getStudentId() { return studentId; }
    public int getUserId() { return userId; }
    public String getName() { return name; }
    public int getYearLevel() { return yearLevel; }
}
