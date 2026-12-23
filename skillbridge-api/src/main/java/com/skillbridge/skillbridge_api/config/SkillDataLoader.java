package com.skillbridge.skillbridge_api.config;

import com.skillbridge.skillbridge_api.entity.Skill;
import com.skillbridge.skillbridge_api.repository.SkillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Order(1)
public class SkillDataLoader implements CommandLineRunner {

    private final SkillRepository skillRepository;

    public SkillDataLoader(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public void run(String... args) {
        if (skillRepository.count() > 0) return;

        String[][] data = {
            {"Java", "Programming"}, {"Python", "Programming"}, {"JavaScript", "Programming"},
            {"TypeScript", "Programming"}, {"C++", "Programming"}, {"SQL", "Data"},
            {"Data Analysis", "Data"}, {"Machine Learning", "Data"}, {"Excel", "Data"},
            {"HTML & CSS", "Web"}, {"Vue.js", "Web"}, {"React", "Web"}, {"Spring Boot", "Web"},
            {"UI/UX Design", "Design"}, {"Figma", "Design"}, {"Photoshop", "Design"},
            {"Video Editing", "Design"}, {"Photography", "Design"},
            {"Public Speaking", "Communication"}, {"Content Writing", "Communication"},
            {"English Speaking", "Language"}, {"Spanish", "Language"}, {"French", "Language"},
            {"German", "Language"}, {"Hindi", "Language"},
            {"Guitar", "Music"}, {"Piano", "Music"}, {"Singing", "Music"},
            {"Cooking", "Lifestyle"}, {"Yoga", "Lifestyle"}, {"Digital Marketing", "Business"},
            {"Project Management", "Business"}
        };

        List<Skill> skills = new ArrayList<>();
        for (String[] row : data) {
            Skill s = new Skill();
            s.setName(row[0]);
            s.setCategory(row[1]);
            skills.add(s);
        }
        skillRepository.saveAll(skills);
    }
}
