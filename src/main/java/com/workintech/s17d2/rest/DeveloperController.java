package com.workintech.s17d2.rest;

import com.workintech.s17d2.model.Developer;
import com.workintech.s17d2.tax.Taxable;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class DeveloperController {
    public Map<Integer, Developer> developers;

    private final Taxable taxable;

    public DeveloperController(Taxable taxable){
        this.taxable = taxable;
    }

    @PostConstruct
    public void init() {
        developers = new HashMap<>();
    }

    @GetMapping("/developers")
    public List<Developer> getAll (){
        return new ArrayList<>(developers.values());
    }

    @GetMapping("/developers/{id}")
    public Developer getDeveloper (@PathVariable int id){
        return developers.get(id);
    }

    @PostMapping("/developers")
    @ResponseStatus(HttpStatus.CREATED)
    public Developer addDeveloper(@RequestBody Developer developer){
        double netSalary =
        switch (developer.getExperience()){
            case JUNIOR ->
                    developer.getSalary() - (developer.getSalary() * taxable.getSimpleTaxRate() / 100);
            case MID ->
                    developer.getSalary() - (developer.getSalary() * taxable.getMiddleTaxRate() / 100);
            case SENIOR ->
                    developer.getSalary() - (developer.getSalary() * taxable.getUpperTaxRate() / 100);
        };
        developer.setSalary(netSalary);
        developers.put(developer.getId(), developer);

        return developer;
    }

    @PutMapping("/developers/{id}")
    public Developer putDeveloper(@PathVariable int id, @RequestBody Developer developer){
        developer.setId(id);
        developers.put(id, developer);
        return developer;
    }

    @DeleteMapping("/developers/{id}")
    public Developer deleteDeveloper(@PathVariable int id){
        return developers.remove(id);
    }

}
