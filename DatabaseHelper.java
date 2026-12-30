import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;

public class DatabaseHelper {

    // Load all data from DB into Main's static lists
    public static void loadAllData() {
        try (Connection conn = DBManager.getConnection()) {
            if (conn == null) return;

            // 1. Load Courses
            admin.getCourses().clear();
            String courseQuery = "SELECT * FROM courses";
            PreparedStatement psCourse = conn.prepareStatement(courseQuery);
            ResultSet rsCourse = psCourse.executeQuery();
            while (rsCourse.next()) {
                course c = new course(
                    rsCourse.getString("code"),
                    rsCourse.getString("name"),
                    rsCourse.getInt("semester"),
                    rsCourse.getInt("credits"),
                    new ArrayList<>() // Prerequisites loaded separately
                );
                c.enrollmentLimit = rsCourse.getInt("enrollment_limit");
                c.syllabus = rsCourse.getString("syllabus");
                c.classTiming = rsCourse.getString("timings");
                admin.getCourses().add(c);
            }

            // 2. Load Prerequisites
            String prereqQuery = "SELECT * FROM prerequisites";
            PreparedStatement psPrereq = conn.prepareStatement(prereqQuery);
            ResultSet rsPrereq = psPrereq.executeQuery();
            while (rsPrereq.next()) {
                String cCode = rsPrereq.getString("course_code");
                String pCode = rsPrereq.getString("prereq_code");
                for (course cr : admin.getCourses()) {
                    if (cr.code.equalsIgnoreCase(cCode)) {
                        cr.preReq.add(pCode);
                    }
                }
            }

            // 3. Load Users (Students, Professors, TAs)
            Main.students.clear();
            Main.professors.clear();
            String userQuery = "SELECT * FROM users";
            PreparedStatement psUser = conn.prepareStatement(userQuery);
            ResultSet rsUser = psUser.executeQuery();
            while (rsUser.next()) {
                String email = rsUser.getString("email");
                String pass = rsUser.getString("password");
                String name = rsUser.getString("name");
                String role = rsUser.getString("role");
                int sem = rsUser.getInt("semester");

                if (role.equals("STUDENT")) {
                    Main.students.add(new student(email, pass, name, sem));
                } else if (role.equals("PROFESSOR")) {
                    Main.professors.add(new prof(email, pass, name));
                } else if (role.equals("TA")) {
                    Main.students.add(new TA(email, pass, name, sem));
                }
            }

            // 4. Load Registrations & Grades
            String regQuery = "SELECT * FROM registrations";
            PreparedStatement psReg = conn.prepareStatement(regQuery);
            ResultSet rsReg = psReg.executeQuery();
            while (rsReg.next()) {
                String sEmail = rsReg.getString("student_email");
                String cCode = rsReg.getString("course_code");
                String grade = rsReg.getString("grade");

                student s = findStudent(sEmail);
                course c = findCourse(cCode);
                if (s != null && c != null) {
                    if (grade == null) {
                        s.currentCourses.add(c);
                        c.enrolledStudents.add(s);
                    } else {
                        s.grades.put(c, grade);
                    }
                }
            }

            // 5. Load Complaints
            Main.complaints.clear();
            String compQuery = "SELECT * FROM complaints";
            PreparedStatement psComp = conn.prepareStatement(compQuery);
            ResultSet rsComp = psComp.executeQuery();
            while (rsComp.next()) {
                student s = findStudent(rsComp.getString("student_email"));
                if (s != null) {
                    Complaint comp = new Complaint(s, rsComp.getString("description"));
                    comp.setId(rsComp.getInt("id"));
                    comp.setStatus(rsComp.getString("status"));
                    Main.complaints.add(comp);
                }
            }

            // 6. Assign Professors to Courses
            for (course c : admin.getCourses()) {
                // We'll need to re-fetch prof_email from courses table or store it in course object
            }
            // Actually, let's re-run course query to set professors
            rsCourse = psCourse.executeQuery();
            while (rsCourse.next()) {
                String pEmail = rsCourse.getString("prof_email");
                if (pEmail != null) {
                    prof p = findProfessor(pEmail);
                    course c = findCourse(rsCourse.getString("code"));
                    if (p != null && c != null) {
                        c.professor = p;
                        if (!p.assignedCourses.contains(c)) p.assignedCourses.add(c);
                    }
                }
            }
            
            // 7. Load Settings
            String settingsQuery = "SELECT * FROM settings WHERE `key` = 'drop_deadline_passed'";
            ResultSet rsSettings = conn.prepareStatement(settingsQuery).executeQuery();
            if (rsSettings.next()) {
                course.dropDeadlinePassed = Boolean.parseBoolean(rsSettings.getString("value"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Helper search methods
    private static student findStudent(String email) {
        for (student s : Main.students) if (s.getEmail().equalsIgnoreCase(email)) return s;
        return null;
    }
    private static prof findProfessor(String email) {
        for (prof p : Main.professors) if (p.getEmail().equalsIgnoreCase(email)) return p;
        return null;
    }
    private static course findCourse(String code) {
        for (course c : admin.getCourses()) if (c.code.equalsIgnoreCase(code)) return c;
        return null;
    }

    // --- Save/Update Methods ---

    public static void saveUser(user u, String role, int sem) {
        String query = "INSERT INTO users (email, password, name, role, semester) VALUES (?, ?, ?, ?, ?) " +
                       "ON DUPLICATE KEY UPDATE password=?, name=?, semester=?";
        try (Connection conn = DBManager.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, u.getEmail());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getName());
            ps.setString(4, role);
            ps.setInt(5, sem);
            ps.setString(6, u.getPassword());
            ps.setString(7, u.getName());
            ps.setInt(8, sem);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void addRegistration(String sEmail, String cCode) {
        String query = "INSERT IGNORE INTO registrations (student_email, course_code) VALUES (?, ?)";
        try (Connection conn = DBManager.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, sEmail);
            ps.setString(2, cCode);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void removeRegistration(String sEmail, String cCode) {
        String query = "DELETE FROM registrations WHERE student_email=? AND course_code=?";
        try (Connection conn = DBManager.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, sEmail);
            ps.setString(2, cCode);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void updateGrade(String sEmail, String cCode, String grade) {
        String query = "UPDATE registrations SET grade=? WHERE student_email=? AND course_code=?";
        try (Connection conn = DBManager.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, grade);
            ps.setString(2, sEmail);
            ps.setString(3, cCode);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void saveComplaint(Complaint c) {
        String query = "INSERT INTO complaints (student_email, description, status) VALUES (?, ?, ?)";
        try (Connection conn = DBManager.getConnection(); PreparedStatement ps = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getStudent().getEmail());
            ps.setString(2, c.getDescription());
            ps.setString(3, c.getStatus());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) c.setId(rs.getInt(1));
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void updateComplaintStatus(int id, String status) {
        String query = "UPDATE complaints SET status=? WHERE id=?";
        try (Connection conn = DBManager.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void updateCourse(course c) {
        String query = "UPDATE courses SET syllabus=?, timings=?, enrollment_limit=?, prof_email=? WHERE code=?";
        try (Connection conn = DBManager.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, c.syllabus);
            ps.setString(2, c.classTiming);
            ps.setInt(3, c.enrollmentLimit);
            ps.setString(4, (c.professor != null) ? c.professor.getEmail() : null);
            ps.setString(5, c.code);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void addCourse(course c) {
        String query = "INSERT INTO courses (code, name, semester, credits) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBManager.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, c.code);
            ps.setString(2, c.name);
            ps.setInt(3, c.sem);
            ps.setInt(4, c.credit);
            ps.executeUpdate();
            
            // Add prereqs
            for (String pr : c.preReq) {
                String prQuery = "INSERT INTO prerequisites (course_code, prereq_code) VALUES (?, ?)";
                try (PreparedStatement psPr = conn.prepareStatement(prQuery)) {
                    psPr.setString(1, c.code);
                    psPr.setString(2, pr);
                    psPr.executeUpdate();
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void deleteCourse(String code) {
        String query = "DELETE FROM courses WHERE code=?";
        try (Connection conn = DBManager.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, code);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }
    
    public static void updateSettings(String key, String value) {
        String query = "UPDATE settings SET `value`=? WHERE `key`=?";
        try (Connection conn = DBManager.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, value);
            ps.setString(2, key);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }
    
    public static void saveFeedback(String sEmail, String cCode, String text, Integer rating) {
        String query = "INSERT INTO feedbacks (student_email, course_code, feedback_text, rating) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBManager.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, sEmail);
            ps.setString(2, cCode);
            ps.setString(3, text);
            if (rating != null) ps.setInt(4, rating); else ps.setNull(4, Types.INTEGER);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }
}
