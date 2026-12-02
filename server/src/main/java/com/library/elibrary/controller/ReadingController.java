package com.library.elibrary.controller;

import com.library.elibrary.service.ReadingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reading")
@RequiredArgsConstructor
public class ReadingController {

    private final ReadingService readingService;

    @GetMapping("/{editionId}/status")
    public boolean isRead(@PathVariable Long editionId){
        return  readingService.isRead(editionId);
    }

    @PostMapping("/{editionId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void markAsRead(@PathVariable Long editionId){
        readingService.markAsRead(editionId);
    }
    @DeleteMapping("/{editionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unmarkAsRead(@PathVariable Long editionId){
        readingService.unmarkAsRead(editionId);
    }
}
