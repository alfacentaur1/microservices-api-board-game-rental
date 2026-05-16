package fel.cvut.nss.catalog_service.search;

import fel.cvut.nss.catalog_service.dto.BoardGameSearchDTO;
import lombok.extern.java.Log;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Elasticsearch implementation of board game search operations.
 * Provides full-text search, filtering, and indexing capabilities.
 */
@Log
@Service
public class ElasticBoardGameSearchService implements BoardGameSearchInterface {

    private final BoardGameSearchRepository boardGameSearchRepository;

    public ElasticBoardGameSearchService(BoardGameSearchRepository boardGameSearchRepository) {
        this.boardGameSearchRepository = boardGameSearchRepository;
    }

    @Override
    public void save(BoardGameSearchDTO dto) {
        try {
            BoardGameDocument doc = boardGameSearchRepository.findById(dto.id())
                    .orElse(new BoardGameDocument());
            doc.setId(dto.id());
            doc.setName(dto.name());
            doc.setManufacturer(dto.manufacturer());
            doc.setPrice(dto.price());
            doc.setCategories(dto.categories());
            boardGameSearchRepository.save(doc);
        } catch (Exception e) {
            log.warning("Failed to save board game to Elasticsearch, id=" + dto.id() + ": " + e.getMessage());
        }
    }

    @Override
    public Optional<BoardGameSearchDTO> findById(Long id) {
        try {
            return boardGameSearchRepository.findById(id)
                    .map(this::toDto);
        } catch (Exception e) {
            log.warning("Failed to find board game by id=" + id + " in Elasticsearch: " + e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public List<BoardGameSearchDTO> findByCategories(String category) {
        try {
            return boardGameSearchRepository.findByCategories(category).stream()
                    .map(this::toDto)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warning("Failed to search board games by category=" + category + " in Elasticsearch: " + e.getMessage());
            return List.of();
        }
    }

    @Override
    public List<BoardGameSearchDTO> findByName(String name) {
        try {
            return boardGameSearchRepository.findByNameContainingIgnoreCase(name).stream()
                    .map(this::toDto)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warning("Failed to search board games by name=" + name + " in Elasticsearch: " + e.getMessage());
            return List.of();
        }
    }

    @Override
    public List<BoardGameSearchDTO> findByManufacturer(String manufacturer) {
        try {
            return boardGameSearchRepository.findByManufacturer(manufacturer).stream()
                    .map(this::toDto)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warning("Failed to search board games by manufacturer=" + manufacturer + " in Elasticsearch: " + e.getMessage());
            return List.of();
        }
    }

    @Override
    public List<BoardGameSearchDTO> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        try {
            return boardGameSearchRepository.findByPriceBetween(minPrice, maxPrice).stream()
                    .map(this::toDto)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warning("Failed to search board games by price range in Elasticsearch: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Converts a board game document to a DTO.
     *
     * @param doc the Elasticsearch document
     * @return converted DTO
     */
    private BoardGameSearchDTO toDto(BoardGameDocument doc) {
        return new BoardGameSearchDTO(
                doc.getId(),
                doc.getName(),
                doc.getManufacturer(),
                doc.getPrice(),
                doc.getCategories()
        );
    }
}
