package com.futuredyme.REST.AcademicScheduling;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.REST.AcademicScheduling.DTO.*;
import com.futuredyme.REST.AcademicScheduling.Services.*;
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
    @Autowired
    private AuthenticationService authenticationService;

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
        return StudentService.getYearGroupDTOs(yearGroups);
    }

    @GetMapping("/schedules")
    public ScheduleInstance getSchedule(@RequestParam(value = "id", required = false) Integer id) {
        Integer instanceId = (id == null || id <=0 ) ? 1 : id;
        return scheduleService.getScheduleInstance(instanceId);
    }

    @GetMapping("/electives-stored")
    public List<List<ElectiveDTO>> getElectivesStored(@RequestParam(value = "yearGroup") Integer yearGroup) {
        return ElectiveService.getElectiveCarouselStoredMappings(yearGroup);
    }

    @GetMapping("/electives-default")
    public List<List<ElectiveDTO>> getElectivesDefault(@RequestParam(value = "yearGroup") Integer yearGroup) {
        return ElectiveService.getElectiveCarouselDefaultMappings(yearGroup);
    }

    @GetMapping("/courses")
    public List<Course> getCourses() {
        return AcademicDataService.getCourses();
    }

    @PostMapping("authenticate")
    public UserDTO getAuthenticationResponse()  {
        UserDTO userDTO = new UserDTO();
        userDTO.setEmail("person@domain.com");
        userDTO.setName("A Name");
        return userDTO;
    }

}
