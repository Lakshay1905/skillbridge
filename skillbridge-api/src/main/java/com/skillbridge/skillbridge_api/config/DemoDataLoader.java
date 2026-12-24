package com.skillbridge.skillbridge_api.config;

import com.skillbridge.skillbridge_api.entity.Skill;
import com.skillbridge.skillbridge_api.entity.User;
import com.skillbridge.skillbridge_api.entity.UserSkill;
import com.skillbridge.skillbridge_api.enums.ProficiencyLevel;
import com.skillbridge.skillbridge_api.enums.SkillType;
import com.skillbridge.skillbridge_api.repository.SkillRepository;
import com.skillbridge.skillbridge_api.repository.UserRepository;
import com.skillbridge.skillbridge_api.repository.UserSkillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Order(2)
@ConditionalOnProperty(name = "app.seed-demo-users", havingValue = "true")
public class DemoDataLoader implements CommandLineRunner {

    public static final String DEMO_PASSWORD = "demo1234";

    private static final String[][] DEMO = {
        {"Alex", "Delhi", "Backend student who loves Java.", "Java,Python", "UI/UX Design,Figma,Vue.js"},
        {"Sarah", "Mumbai", "Designer who wants to learn backend.", "UI/UX Design,Figma", "Java,SQL"},
        {"Rohan", "Pune", "Data analyst.", "SQL,Data Analysis,Excel", "Python,Java"},
        {"Priya", "Delhi", "Language teacher.", "Spanish,French", "English Speaking,Public Speaking"},
        {"Arjun", "Kochi", "Plays guitar every day.", "Guitar", "Piano,Singing"},
        {"Meera", "Chennai", "ML enthusiast.", "Python,Machine Learning", "Java,Vue.js"},
        {"Karan", "Jaipur", "Frontend developer.", "Vue.js,TypeScript,HTML & CSS", "Java,Spring Boot"},
        {"Anita", "Bangalore", "Speaker and coach.", "Public Speaking,English Speaking", "Spanish,Yoga"},
        {"Vikram", "Hyderabad", "Spring Boot developer.", "Spring Boot,Java", "UI/UX Design,Figma"},
        {"Neha", "Delhi", "Photographer.", "Photography,Video Editing", "Photoshop,Digital Marketing"},
        {"Sameer", "Lucknow", "Marketer.", "Digital Marketing,Content Writing", "Photography,Excel"},
        {"Divya", "Kochi", "Yoga teacher.", "Yoga,Cooking", "Hindi,German"},
        {"Rahul", "Noida", "Web developer.", "React,JavaScript", "Python,SQL,Machine Learning"},
        {"Isha", "Chandigarh", "Musician.", "Piano,Singing", "Guitar,Cooking"},
        {"Tarun", "Indore", "Project manager.", "Project Management,Excel", "Public Speaking,Content Writing"},
        {"Zoya", "Delhi", "Language lover.", "Hindi,German", "Yoga,French"},
        {"Aditya", "Kolkata", "Competitive programmer.", "C++,Python", "Data Analysis,SQL"},
        {"Lakshmi", "Trivandrum", "Visual designer.", "Photoshop,Figma", "Photography,UI/UX Design,Java"},
        {"Nikhil", "Gurugram", "Full-stack developer.", "Java,Python,SQL", "Figma,UI/UX Design,React"},
    };

    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataLoader(UserRepository userRepository, SkillRepository skillRepository,
                          UserSkillRepository userSkillRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.userSkillRepository = userSkillRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.existsByEmail("alex@demo.test")) return;

        Map<String, Skill> skills = skillRepository.findAll().stream()
                .collect(Collectors.toMap(Skill::getName, Function.identity()));
        String hash = passwordEncoder.encode(DEMO_PASSWORD);

        for (String[] row : DEMO) {
            User user = new User();
            user.setName(row[0] + " (demo)");
            user.setEmail(row[0].toLowerCase() + "@demo.test");
            user.setPasswordHash(hash);
            user.setCity(row[1]);
            user.setBio(row[2]);
            user = userRepository.save(user);

            List<UserSkill> list = new ArrayList<>();
            addSkills(list, user, skills, row[3], SkillType.OFFERED, ProficiencyLevel.ADVANCED);
            addSkills(list, user, skills, row[4], SkillType.WANTED, ProficiencyLevel.BEGINNER);
            userSkillRepository.saveAll(list);
        }
    }

    private void addSkills(List<UserSkill> list, User user, Map<String, Skill> skills, String names,
                           SkillType type, ProficiencyLevel level) {
        for (String name : names.split(",")) {
            Skill skill = skills.get(name.trim());
            if (skill == null) throw new IllegalStateException("Demo skill missing from catalog: " + name);
            UserSkill us = new UserSkill();
            us.setUser(user);
            us.setSkill(skill);
            us.setType(type);
            us.setProficiency(level);
            list.add(us);
        }
    }
}
