package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.AssignSalaryStructureEntity;
import com.rytways.service.AssignSalaryStructureService;

@RestController
@RequestMapping("/assignSalary")
public class AssignSalaryStructureController {

    @Autowired
    private AssignSalaryStructureService service;

    @GetMapping("/getall")
    public List<AssignSalaryStructureEntity> getAll() {
        return service.getall();
    }

    @PostMapping("/create")
    public List<AssignSalaryStructureEntity> create(
            @RequestBody List<AssignSalaryStructureEntity> entities) {
        return service.create(entities);
    }

//    @PutMapping("/update/{id}/{salary}/{year}/{month}")
//    public AssignSalaryStructureEntity updateSalary(
//            @PathVariable Long id,
//            @PathVariable Double salary,@PathVariable int year,@PathVariable int month) {
//        return service.updateSalary(id, salary,year,month);
//    }

    @DeleteMapping("/delete/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
