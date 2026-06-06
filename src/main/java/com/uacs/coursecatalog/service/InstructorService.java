package com.uacs.coursecatalog.service;

import com.uacs.coursecatalog.dto.*;
import com.uacs.coursecatalog.entity.Instructor;
import com.uacs.coursecatalog.exception.GlobalExceptionHandler;
import com.uacs.coursecatalog.repository.InstructorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InstructorService {

    private final InstructorRepository instructorRepo;

    @Transactional
    public InstructorDto.Response register(InstructorDto.Request req) {
        if (instructorRepo.existsByEmail(req.getEmail())) {
            throw new com.uacs.coursecatalog.exception.ConflictException(
                    "Instructor with email " + req.getEmail() + " already exists");
        }
        Instructor saved = instructorRepo.save(
                Instructor.builder()
                        .name(req.getName())
                        .email(req.getEmail())
                        .bio(req.getBio())
                        .build()
        );
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<InstructorDto.Response> findAll() {
        return instructorRepo.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public InstructorDto.DetailResponse findById(Long id) {
        Instructor inst = instructorRepo.findById(id)
                .orElseThrow(() -> new com.uacs.coursecatalog.exception.ResourceNotFoundException(
                        "Instructor not found: " + id));
        return InstructorDto.DetailResponse.builder()
                .id(inst.getId())
                .name(inst.getName())
                .email(inst.getEmail())
                .bio(inst.getBio())
                .courses(inst.getCourses().stream().map(c ->
                        CourseDto.Summary.builder()
                                .id(c.getId())
                                .title(c.getTitle())
                                .category(c.getCategory())
                                .level(c.getLevel())
                                .language(c.getLanguage())
                                .instructorName(inst.getName())
                                .lessonCount((int) c.getLessons().stream()
                                        .filter(l -> !l.isDeleted()).count())
                                .build()
                ).toList())
                .build();
    }

    @Transactional
    public InstructorDto.Response update(Long id, InstructorDto.Request req) {
        Instructor inst = instructorRepo.findById(id)
                .orElseThrow(() -> new com.uacs.coursecatalog.exception.ResourceNotFoundException(
                        "Instructor not found: " + id));
        if (!inst.getEmail().equals(req.getEmail()) && instructorRepo.existsByEmail(req.getEmail())) {
            throw new com.uacs.coursecatalog.exception.ConflictException(
                    "Email already taken: " + req.getEmail());
        }
        inst.setName(req.getName());
        inst.setEmail(req.getEmail());
        inst.setBio(req.getBio());
        return toResponse(instructorRepo.save(inst));
    }

    @Transactional
    public void delete(Long id) {
        if (!instructorRepo.existsById(id)) {
            throw new com.uacs.coursecatalog.exception.ResourceNotFoundException(
                    "Instructor not found: " + id);
        }
        instructorRepo.deleteById(id);
    }

    private InstructorDto.Response toResponse(Instructor inst) {
        return InstructorDto.Response.builder()
                .id(inst.getId())
                .name(inst.getName())
                .email(inst.getEmail())
                .bio(inst.getBio())
                .courseCount(inst.getCourses().size())
                .build();
    }
}
