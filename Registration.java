import java.sql.Date;

public class Registration {
    private int regId;
    private Student student;
    private Course course;
    private Date regDate;

    public Registration(int regId, Student student, Course course, Date regDate) {
        this.regId = regId;
        this.student = student;
        this.course = course;
        this.regDate = regDate;
    }

    public int getRegId() { return regId; }
    public Student getStudent() { return student; }
    public Course getCourse() { return course; }
    public Date getRegDate() { return regDate; }
}
