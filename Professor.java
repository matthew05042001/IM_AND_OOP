public class Professor {
    private int professorId;
    private int userId;
    private String name;
    private String department;

    public Professor(int professorId, int userId, String name, String department) {
        this.professorId = professorId;
        this.userId = userId;
        this.name = name;
        this.department = department;
    }

    public int getProfessorId() { return professorId; }
    public int getUserId() { return userId; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
}
