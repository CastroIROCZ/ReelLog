package edu.cpp.reellog.fishing;

import edu.cpp.reellog.contracts.CatchEvent;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.*;
import java.time.*;
import java.util.*;

@Service
class DiaryService {
    private final DiaryRepository repository;
    private final CatchValidation validator;
    private final CatchSubject subject;
    private final CatchSubmission publicSubmission, privateSubmission;

    DiaryService(DiaryRepository repository, CatchValidation validator, CatchSubject subject) {
        this.repository = repository;
        this.validator = validator;
        this.subject = subject;
        publicSubmission = new CatchSubmission.Public(repository, subject);
        privateSubmission = new CatchSubmission.Private(repository, subject);
    }

    @Transactional(readOnly = true)
    List<DiaryView> list(String owner) {
        return repository.findByOwnerOrderByCaughtDateDesc(owner).stream()
                .map(DiaryEntry::view)
                .toList();
    }

    @Transactional
    DiaryView save(String owner, String id, DiaryInput input, MultipartFile file) {
        validator.validate(input);
        DiaryEntry old = id == null ? null : owned(owner, id);
        boolean wasPublic = old != null && old.publicEntry;
        byte[] image = old == null || input.removePhoto() ? null : old.photo;
        String type = image == null ? null : old.photoType;
        if (file != null && !file.isEmpty()) {
            if (file.getSize() > 5 * 1024 * 1024) CatchValidation.fail("Image exceeds 5 MB");
            try {
                image = file.getBytes();
                type = photoType(image);
            } catch (IOException ex) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot read photo");
            }
        }
        boolean visible = Boolean.TRUE.equals(input.publicEntry());
        Instant published = visible ? (wasPublic ? old.publishedAt : Instant.now()) : null;
        DiaryEntry entry =
                DiaryEntry.builder(id == null ? UUID.randomUUID().toString() : id, owner, input)
                        .details(input)
                        .image(image, type)
                        .publication(old == null ? 1 : old.eventVersion + 1, published)
                        .build();
        return (visible ? publicSubmission : privateSubmission).submit(entry, wasPublic).view();
    }

    @Transactional
    DiaryView visibility(String owner, String id, boolean visible) {
        DiaryEntry e = owned(owner, id);
        if (e.publicEntry == visible) return e.view();
        boolean was = e.publicEntry;
        e.publicEntry = visible;
        e.eventVersion++;
        e.publishedAt = visible ? Instant.now() : null;
        return (visible ? publicSubmission : privateSubmission).submit(e, was).view();
    }

    @Transactional
    void delete(String owner, String id) {
        DiaryEntry e = owned(owner, id);
        if (e.publicEntry) subject.notifyObservers(new CatchEvent(id, e.eventVersion + 1, null));
        repository.delete(e);
    }

    @Transactional(readOnly = true)
    Photo photo(String owner, String id) {
        DiaryEntry e =
                repository
                        .findById(id)
                        .filter(d -> d.publicEntry || d.owner.equals(owner))
                        .orElseThrow(DiaryService::missing);
        if (e.photo == null) throw missing();
        return new Photo(e.photo, e.photoType);
    }

    private DiaryEntry owned(String owner, String id) {
        return repository.lockOwned(id, owner).orElseThrow(DiaryService::missing);
    }

    private static ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Catch not found");
    }

    static String photoType(byte[] b) {
        if (b.length >= 8
                && (b[0] & 255) == 137
                && b[1] == 80
                && b[2] == 78
                && b[3] == 71
                && b[4] == 13
                && b[5] == 10
                && b[6] == 26
                && b[7] == 10) return "image/png";
        if (b.length >= 3 && (b[0] & 255) == 255 && (b[1] & 255) == 216 && (b[2] & 255) == 255)
            return "image/jpeg";
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Only PNG and JPEG images are accepted");
    }

    record Photo(byte[] bytes, String type) {}
}
