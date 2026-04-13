package fel.cvut.nss.catalog_service.service;

import fel.cvut.nss.catalog_service.Model.Category;
import fel.cvut.nss.catalog_service.exception.CategoryAlreadyExistsException;
import fel.cvut.nss.catalog_service.repository.BoardGameRepository;
import fel.cvut.nss.catalog_service.repository.CategoryRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class CatalogService {
    private final CategoryRepository categoryRepository;

    public CatalogService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public Category addCategory(String name) {
        if (categoryRepository.existsByName(name)) {
            throw new CategoryAlreadyExistsException(name);
        }

        Category category = new Category();
        category.setName(name);
        return categoryRepository.save(category);
    }
}
