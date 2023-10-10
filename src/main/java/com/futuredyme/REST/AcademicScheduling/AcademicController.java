package com.futuredyme.REST.AcademicScheduling;

import com.futuredyme.REST.AcademicScheduling.DTO.ElectiveDTO;
import com.futuredyme.REST.AcademicScheduling.DTO.ScheduleInstance;
import com.futuredyme.REST.AcademicScheduling.DTO.Student;
import com.futuredyme.REST.AcademicScheduling.DTO.YearGroupDTO;
import com.futuredyme.REST.AcademicScheduling.Services.ElectiveService;
import com.futuredyme.REST.AcademicScheduling.Services.ScheduleService;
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
    @Autowired
    private ScheduleService scheduleService;
    @Autowired
    private ElectiveService electiveService;

    @GetMapping("/students")
    public List<Student> getStudents(@RequestParam(value = "q", required = false) String q) {
        if (q != null && !q.isEmpty()) {
            return studentService.getStudentsByName(q);
        } else {
            return studentService.getStudents();
        }
    }

    @GetMapping("/yeargroups")
    public List<YearGroupDTO> getYearGroups(@RequestParam(value = "yearGroups", required = false) List<Integer> yearGroups) {
        return studentService.getYearGroupDTOs(yearGroups);
    }

    @GetMapping("/schedules")
    public ScheduleInstance getSchedule(@RequestParam(value = "id", required = false) Integer id) {
        Integer instanceId = (id == null || id <=0 ) ? 1 : id;
        return scheduleService.getScheduleInstance(instanceId);
    }

    @GetMapping("/electives")
    public List<List<ElectiveDTO>> getElectives(@RequestParam(value = "yearGroup") Integer yearGroup) {
        return electiveService.getElectiveCarousel(yearGroup);
    }

}
