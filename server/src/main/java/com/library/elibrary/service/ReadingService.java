package com.library.elibrary.service;

import com.library.elibrary.entity.Edition;
import com.library.elibrary.entity.ReadingHistory;
import com.library.elibrary.entity.User;
import com.library.elibrary.exception.BadRequestException;
import com.library.elibrary.exception.ResourceNotFoundException;
import com.library.elibrary.repository.EditionRepository;
import com.library.elibrary.repository.ReadingHistoryRepository;
import com.library.elibrary.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReadingService {

    private final ReadingHistoryRepository readingHistoryRepository;
    private final EditionRepository editionRepository;
    private final CurrentUserService currentUserService;

    public boolean isRead(Long editionId){
        User user = currentUserService.getCurrentUserOrNull();
        if(user == null) return false;
        return readingHistoryRepository.existsByUserIdAndEditionId(user.getId(), editionId);
    }

    @Transactional
    public void markAsRead(Long editionId){
        User user = currentUserService.getCurrentUser();
        if(readingHistoryRepository.existsByUserIdAndEditionId(user.getId(), editionId)){
            throw new BadRequestException("Книга уже отмечена как прочитанная");
        }
        Edition edition = editionRepository.findById(editionId).orElseThrow(
                () -> new ResourceNotFoundException("Издание не найдено: id="+editionId));

        ReadingHistory history = new ReadingHistory();
        history.setUser(user);
        history.setEdition(edition);
        history.setReadAt(LocalDateTime.now());
        readingHistoryRepository.save(history);
    }

    @Transactional
    public void unmarkAsRead(Long editionId){
        User user = currentUserService.getCurrentUser();
        if(!readingHistoryRepository.existsByUserIdAndEditionId(user.getId(), editionId))
            throw new BadRequestException("Книга не отмечена как прочитанная");
        readingHistoryRepository.deleteByUserIdAndEditionId(user.getId(), editionId);
    }
}
