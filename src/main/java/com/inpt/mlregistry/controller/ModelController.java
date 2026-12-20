package com.inpt.mlregistry.controller;


import com.inpt.mlregistry.dto.ModelCreateDTO;
import com.inpt.mlregistry.dto.ModelFullDTO;
import com.inpt.mlregistry.dto.ModelPreviewDTO;
import com.inpt.mlregistry.model.Model;
import com.inpt.mlregistry.service.ModelService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/models")
public class ModelController {
    private ModelService modelService ;
    public ModelController(ModelService m){
        this.modelService = m ;
    }
    @GetMapping
    public ResponseEntity<Page<ModelPreviewDTO>> getAllModels(){
        Page<ModelPreviewDTO> m = modelService.getAllModels(0 , 10);
        return ResponseEntity.ok(m);
    }
    @GetMapping("/{id}")
    public ResponseEntity<ModelFullDTO> getModelById(@PathVariable String id){
        ModelFullDTO m = modelService.findModelById(id);
        return ResponseEntity.ok(m);
    }
    @GetMapping("/user/{id}")
    public ResponseEntity<Page<ModelPreviewDTO>> getUserModels(@PathVariable String id){
        Page<ModelPreviewDTO> models = modelService.findByUserId(id , 0 , 10);
        return ResponseEntity.ok(models);
    }
    @GetMapping("/tags/{tag}")
    public ResponseEntity<Page<ModelPreviewDTO>> getModelsByTags(@PathVariable String tag){
        Page<ModelPreviewDTO> models = modelService.findModelByTag(tag , 0 , 10);
        return ResponseEntity.ok(models);
    }
    @PostMapping
    public ResponseEntity<ModelFullDTO> createModel(@RequestBody ModelCreateDTO m) throws Exception {
        return ResponseEntity.status(201).body(modelService.createModel(m));
    }
    @PutMapping("/{id}")
    public ResponseEntity<ModelFullDTO> updateModel(@RequestBody ModelCreateDTO m , @PathVariable String id){
        return ResponseEntity.ok(modelService.updateModelById(m , id));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteModel(@PathVariable String id){
        return ResponseEntity.ok(modelService.deleteModel(id));
    }
}
