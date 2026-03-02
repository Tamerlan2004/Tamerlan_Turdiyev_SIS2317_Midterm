package core.controllers;

import core.entities.Course;
import core.entities.Lesson;
import core.entities.Student;
import core.entities.StudentProfile;
import core.repositories.CourseRepository;
import core.repositories.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class WebController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/students")
    public String listStudents(Model model) {
        model.addAttribute("students", studentRepository.findAll());
        return "students";
    }

    @GetMapping("/students/new")
    public String newStudent(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("profile", new StudentProfile());
        return "student-form";
    }

    @PostMapping("/students")
    public String saveStudent(@ModelAttribute Student student,
                              @RequestParam String address,
                              @RequestParam String phone,
                              @RequestParam String birthDate,
                              Model model) {  // ← добавь Model для ошибок

        // Проверка на уникальность email
        if (studentRepository.findByEmail(student.getEmail()).isPresent()) {
            model.addAttribute("error", "Студент с таким email уже существует!");
            model.addAttribute("student", student);
            model.addAttribute("profile", new StudentProfile());
            return "student-form";  // возвращаем форму с ошибкой
        }

        StudentProfile profile = new StudentProfile();
        profile.setAddress(address);
        profile.setPhone(phone);
        profile.setBirthDate(java.time.LocalDate.parse(birthDate));
        student.setProfile(profile);
        studentRepository.save(student);
        return "redirect:/students";
    }

    @GetMapping("/courses")
    public String listCourses(Model model) {
        model.addAttribute("courses", courseRepository.findAll());
        return "courses";
    }

    @GetMapping("/courses/new")
    public String newCourse(Model model) {
        model.addAttribute("course", new Course());
        return "course-form";
    }

    @PostMapping("/courses")
    public String saveCourse(@ModelAttribute Course course) {
        courseRepository.save(course);
        return "redirect:/courses";
    }

    @GetMapping("/assign")
    public String assignForm(Model model) {
        model.addAttribute("students", studentRepository.findAll());
        model.addAttribute("courses", courseRepository.findAll());
        return "assign";
    }

    @PostMapping("/assign")
    public String assign(@RequestParam Long studentId, @RequestParam Long courseId) {
        Student student = studentRepository.findById(studentId).orElseThrow();
        Course course = courseRepository.findById(courseId).orElseThrow();
        student.getCourses().add(course);
        studentRepository.save(student);
        return "redirect:/students";
    }

    @GetMapping("/courses/{courseId}/lessons/new")
    public String newLesson(@PathVariable Long courseId, Model model) {
        model.addAttribute("lesson", new Lesson());
        model.addAttribute("courseId", courseId);
        return "lesson-form";
    }

    @PostMapping("/courses/{courseId}/lessons")
    public String saveLesson(@PathVariable Long courseId, @ModelAttribute Lesson lesson) {
        Course course = courseRepository.findById(courseId).orElseThrow();
        lesson.setCourse(course);
        course.getLessons().add(lesson);
        courseRepository.save(course);
        return "redirect:/courses";
    }

    @DeleteMapping("/students/{id}")
    public String deleteStudentWeb(@PathVariable Long id) {
        studentRepository.deleteById(id);
        return "redirect:/students";
    }
}