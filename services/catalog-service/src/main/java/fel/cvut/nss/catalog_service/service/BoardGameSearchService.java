package fel.cvut.nss.catalog_service.service;

import fel.cvut.nss.catalog_service.dto.BoardGameSearchDTO;

import java.util.List;
import java.util.Optional;

public interface BoardGameSearchService {
    void save(BoardGameSearchDTO dto);
    Optional<BoardGameSearchDTO> findById(Long id);
    List<BoardGameSearchDTO> findByCategories(String category);
}
