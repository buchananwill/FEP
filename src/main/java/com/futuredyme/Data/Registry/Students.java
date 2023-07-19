package com.futuredyme.Data.Registry;

import com.futuredyme.Data.Interface.Student;

import java.util.ArrayList;

public class Students {
    private ArrayList<Student> studentList;

    public Students() {
        this.studentList = new ArrayList<Student>();
    }

    public ArrayList<Student> getStudentList() {
        return this.studentList;
    }

    public void addStudent(Student student) {
        this.studentList.add(student);
    }

}
