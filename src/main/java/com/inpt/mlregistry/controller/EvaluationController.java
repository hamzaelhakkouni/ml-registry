package com.inpt.mlregistry.controller;

import com.inpt.mlregistry.dto.EvaluationCreateDTO;
import com.inpt.mlregistry.model.Evaluation;
import com.inpt.mlregistry.service.EvaluationService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/api/evaluations")
public class EvaluationController {
    private EvaluationService ev ;
    public EvaluationController(EvaluationService e){
        this.ev = e ;
    }
    @GetMapping
    public ResponseEntity<Page<Evaluation>> getAllEvaluation(){
        return ResponseEntity.ok(ev.getAllEvaluation(0 , 10));
    }
    @GetMapping("/models/{id}")
    public ResponseEntity<Page<Evaluation>> getEvaluationByModel(@PathVariable String id){
        return ResponseEntity.ok(ev.getAllEvaluationByModel(0 , 10 , id));
    }
    @GetMapping("/users/{id}")
    public ResponseEntity<Page<Evaluation>> getEvaluationByUser(@PathVariable String id){
        return ResponseEntity.ok(ev.getAllEvaluationByUser(0 , 10 , id));
    }
    @PostMapping
    public ResponseEntity<Evaluation> createEvaluation(@RequestBody EvaluationCreateDTO evc){

        return ResponseEntity.status(201).body(ev.createEvaluation(evc));
    }
    @DeleteMapping("/ {id}")
    public ResponseEntity<String> deleteEvaluation (@PathVariable String id){
        return ResponseEntity.ok(ev.deleteEvaluation(id));
    }
}
