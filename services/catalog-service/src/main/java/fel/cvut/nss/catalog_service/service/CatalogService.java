package fel.cvut.nss.catalog_service.service;

import fel.cvut.nss.catalog_service.Model.BoardGame;
import fel.cvut.nss.catalog_service.Model.Category;
import fel.cvut.nss.catalog_service.dto.BoardGameRequestDTO;
import fel.cvut.nss.catalog_service.exception.CategoryAlreadyExistsException;
import fel.cvut.nss.catalog_service.exception.CategoryNotFoundException;
import fel.cvut.nss.catalog_service.Model.Category;
import fel.cvut.nss.catalog_service.exception.CategoryAlreadyExistsException;
import fel.cvut.nss.catalog_service.repository.BoardGameRepository;
import fel.cvut.nss.catalog_service.repository.CategoryRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CatalogService {
    private final CategoryRepository categoryRepository;
    private final BoardGameRepository boardGameRepository;

    public CatalogService(CategoryRepository categoryRepository, BoardGameRepository boardGameRepository) {
        this.categoryRepository = categoryRepository;
        this.boardGameRepository = boardGameRepository;

    @Transactional
    public Category addCategory(String name) {
        if (categoryRepository.existsByName(name)) {
            throw new CategoryAlreadyExistsException(name);
        }

        Category category = new Category();
        category.setName(name);
        return categoryRepository.save(category);
    }

    @Transactional
    public BoardGame addBoardGame(BoardGameRequestDTO dto) {
        BoardGame game = new BoardGame();
        game.setName(dto.name());
        game.setDescription(dto.description());
        game.setManufacturer(dto.manufacturer());
        game.setPrice(dto.price());

        if (dto.categoryIds() != null && !dto.categoryIds().isEmpty()) {
            Set<Category> categories = dto.categoryIds().stream()
                    .map(id -> categoryRepository.findById(id)
                            .orElseThrow(() -> new CategoryNotFoundException("Category with id " + id + " not found")))
                    .collect(Collectors.toSet());

            game.setCategories(categories);
        }
        return boardGameRepository.save(game);
    }
}
