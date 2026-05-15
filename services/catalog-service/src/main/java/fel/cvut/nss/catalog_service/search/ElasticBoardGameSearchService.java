package fel.cvut.nss.catalog_service.search;

import fel.cvut.nss.catalog_service.dto.BoardGameSearchDTO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ElasticBoardGameSearchService implements BoardGameSearchInterface {

    private final BoardGameSearchRepository boardGameSearchRepository;

    public ElasticBoardGameSearchService(BoardGameSearchRepository boardGameSearchRepository) {
        this.boardGameSearchRepository = boardGameSearchRepository;
    }

    @Override
    public void save(BoardGameSearchDTO dto) {
        BoardGameDocument doc = boardGameSearchRepository.findById(dto.id())
                .orElse(new BoardGameDocument());
        doc.setId(dto.id());
        doc.setName(dto.name());
        doc.setCategories(dto.categories());
        boardGameSearchRepository.save(doc);
    }

    @Override
    public Optional<BoardGameSearchDTO> findById(Long id) {
        return boardGameSearchRepository.findById(id)
                .map(this::toDto);
    }

    @Override
    public List<BoardGameSearchDTO> findByCategories(String category) {
        return boardGameSearchRepository.findByCategories(category).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private BoardGameSearchDTO toDto(BoardGameDocument doc) {
        return new BoardGameSearchDTO(doc.getId(), doc.getName(), doc.getCategories());
    }
}
