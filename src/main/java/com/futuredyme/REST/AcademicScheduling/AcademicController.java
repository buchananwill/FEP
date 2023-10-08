package com.futuredyme.REST.AcademicScheduling;

import com.futuredyme.REST.AcademicScheduling.DTO.Student;
import com.futuredyme.REST.AcademicScheduling.DTO.YearGroup;
import com.futuredyme.REST.AcademicScheduling.Services.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/academic")
public class AcademicController {

    @Autowired
    private StudentService studentService;

    @GetMapping("/students")
    public List<Student> getStudents(@RequestParam(value = "q", required = false) String q) {
        if (q != null && !q.isEmpty()) {
            return studentService.getStudentsByName(q);
        } else {
            return studentService.getStudents();
        }
    }

    @GetMapping("/yeargroups")
    public List<YearGroup> getYearGroups() {
        return studentService.getYearGroups();
    }

}
