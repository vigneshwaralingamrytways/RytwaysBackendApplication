package com.rytways.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ExpenseCatagoryEntity;
import com.rytways.service.ExpenseCatagoryService;

@RestController
@RequestMapping("/expenseCatagory")
public class ExpenseCatagoryController {
    
    @Autowired
    private ExpenseCatagoryService expenseCatagoryService;
    
    
    @PostMapping("/create")
    public ResponseEntity<ExpenseCatagoryEntity> create(@RequestBody ExpenseCatagoryEntity expcat) {
        return new ResponseEntity<>(expenseCatagoryService.create(expcat), HttpStatus.OK);
    }
    
    @GetMapping("/getall")
    public ResponseEntity<List<ExpenseCatagoryEntity>> getall() {
        return new ResponseEntity<>(expenseCatagoryService.getallExpenseCatogory(), HttpStatus.OK);
    }
    
    
    @DeleteMapping("/delete/{id}")
    public void delete(@PathVariable long id) {
        expenseCatagoryService.delete(id);
    }

}
